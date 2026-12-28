package io.github.nakulov.strata.dagger.ksp

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.activity.ActivityEntries
import io.github.nakulov.strata.dagger.ksp.app.AppGenerator
import io.github.nakulov.strata.dagger.ksp.code.EntryNames
import io.github.nakulov.strata.dagger.ksp.code.createActivityRouteFile
import io.github.nakulov.strata.dagger.ksp.code.createEntryFile
import io.github.nakulov.strata.dagger.ksp.code.createIndexFile
import io.github.nakulov.strata.dagger.ksp.contract.ContractEntries
import io.github.nakulov.strata.dagger.ksp.duplicate.OwnDeclarations
import io.github.nakulov.strata.dagger.ksp.entry.ActivityRouteModel
import io.github.nakulov.strata.dagger.ksp.entry.EntryReading
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryReader
import io.github.nakulov.strata.dagger.ksp.index.IndexedModules
import io.github.nakulov.strata.dagger.ksp.index.IndexedScreen
import io.github.nakulov.strata.dagger.ksp.injected.OwnInjectedClasses
import io.github.nakulov.strata.dagger.ksp.injected.UnusedClasses
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
import io.github.nakulov.strata.dagger.ksp.stack.StackModulesEntries
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes

private const val STRATA_APP = "io.github.nakulov.strata.dagger.app.StrataApp"
private const val UNRESOLVED_ENTRY = "Тип в объявлении экрана не найден, поэтому StrataAppModule не создан"
private const val UNRESOLVED_CONTRACT = "Тип контракта не найден, поэтому StrataAppModule не создан"
private const val UNRESOLVED_ACTIVITY = "Тип в объявлении Activity не найден, поэтому StrataAppModule не создан"
private const val UNRESOLVED_STACK = "Модуль из @StackModules не найден, поэтому StrataAppModule не создан"

internal class ScreenEntryProcessor(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
    options: Map<String, String>,
) : SymbolProcessor {

    private val reader = ScreenEntryReader()
    private val unusedClasses = UnusedClasses(logger)
    private val appGenerator = AppGenerator(
        codeGenerator = codeGenerator,
        logger = logger,
        options = options,
        unusedClasses = unusedClasses,
    )
    private val ownDeclarations = OwnDeclarations(logger)
    private val ownInjectedClasses = OwnInjectedClasses(codeGenerator)
    private val contractEntries = ContractEntries(
        codeGenerator,
        logger,
        ownDeclarations,
    )
    private val stackModulesEntries = StackModulesEntries(codeGenerator, logger)
    private val activityEntries = ActivityEntries(codeGenerator, logger)
    private val ownScreens = mutableSetOf<IndexedScreen>()

    // Полные имена классов из объявлений модуля.
    private val usedClasses = mutableSetOf<String>()

    // Объявления экранов последнего прохода, у которых тип ещё не найден.
    private var unresolvedEntries = emptyList<KSPropertyDeclaration>()

    // Объявления, из-за которых приложение ещё не собрано, и сообщение о каждом.
    private var blockingEntries: Map<out KSAnnotated, String> = emptyMap()

    // Возвращает объявления, у которых тип ещё не найден: KSP покажет их на следующем проходе. Тип не появился —
    // ошибку на исходной строке показывает компилятор. Приложение ждёт вместе с ними: иначе экран или контракт в него
    // не попал бы.
    override fun process(resolver: Resolver): List<KSAnnotated> {
        processEntries(resolver)
        contractEntries.processNew(resolver)
        stackModulesEntries.processNew(resolver)
        activityEntries.processNew(resolver)
        val unresolvedContracts = contractEntries.unresolved
        val unresolvedStacks = stackModulesEntries.unresolved
        val unresolved = unresolvedEntries.associateWith { _ -> UNRESOLVED_ENTRY } +
            unresolvedContracts.associateWith { _ -> UNRESOLVED_CONTRACT } +
            unresolvedStacks.associateWith { _ -> UNRESOLVED_STACK } +
            activityEntries.unresolved
                .associateWith { _ -> UNRESOLVED_ACTIVITY }
        ownDeclarations.updateDuplicates(resolver)
        ownInjectedClasses.update(resolver)
        unusedClasses.updateApp(resolver)
        val apps = resolver.getSymbolsWithAnnotation(STRATA_APP)
            .filterIsInstance<KSClassDeclaration>()
            .toList()
        blockingEntries = if (apps.isEmpty()) emptyMap() else unresolved
        return if (unresolved.isEmpty()) {
            appGenerator.generate(
                resolver,
                apps,
                own = getOwnModules(),
            )
            emptyList()
        } else {
            (unresolved.keys + apps).toList()
        }
    }

    // Без этой ошибки пользователь увидел бы только сообщение Dagger, что StrataAppModule не найден.
    override fun finish() {
        ownDeclarations.reportDuplicates()
        blockingEntries.forEach { (entry, message) -> logger.error(message, entry) }
        val own = getOwnModules()
        unusedClasses.report(own.injected, own.used)
    }

    // Вместо finish, когда ошибка уже есть: остальные ошибки модуля показываем за ту же сборку.
    override fun onError() {
        ownDeclarations.reportDuplicates()
    }

    private fun getOwnModules(): IndexedModules {
        return IndexedModules(
            screens = ownScreens,
            contracts = contractEntries.contracts,
            activities = activityEntries.activities,
            injected = ownInjectedClasses.classes,
            used = usedClasses + activityEntries.usedClasses,
        )
    }

    // Создаёт код экранов этого прохода.
    private fun processEntries(resolver: Resolver) {
        val readings = resolver.getSymbolsWithAnnotation(StrataTypes.SCREEN_ENTRY)
            .filterIsInstance<KSPropertyDeclaration>()
            .associateWith { property -> reader.read(property) }
        readings.forEach { (property, reading) -> applyReading(property, reading) }
        unresolvedEntries = readings.filterValues { reading -> reading == EntryReading.Unresolved }
            .keys
            .toList()
    }

    private fun applyReading(property: KSPropertyDeclaration, reading: EntryReading) {
        when (reading) {
            is EntryReading.Ready -> generate(property, reading.entry)
            is EntryReading.ReadyActivityRoute -> generateActivityRoute(property, reading.entry)
            is EntryReading.Rejected -> reject(property, reading)
            is EntryReading.Unresolved -> Unit
        }
    }

    private fun reject(property: KSPropertyDeclaration, reading: EntryReading.Rejected) {
        reading.messages.forEach { message -> logger.error(message, property) }
    }

    private fun generate(property: KSPropertyDeclaration, entry: ScreenEntryModel) {
        val names = EntryNames(entry.property)
        val content = entry.content
        writeEntry(
            property = property,
            file = createEntryFile(entry, names),
            names = names,
            routeEntry = entry.routeEntry,
            uses = content.uses,
        )
    }

    private fun generateActivityRoute(property: KSPropertyDeclaration, entry: ActivityRouteModel) {
        val names = EntryNames(entry.property)
        writeEntry(
            property = property,
            file = createActivityRouteFile(entry, names),
            names = names,
            routeEntry = entry.routeEntry,
            uses = emptyList(),
        )
    }

    private fun writeEntry(
        property: KSPropertyDeclaration,
        file: FileSpec,
        names: EntryNames,
        routeEntry: RouteEntry,
        uses: List<ClassName>,
    ) {
        // aggregating: объявление читается при каждой правке модуля. Иначе после правки одного @Component KSP не
        // покажет Dagger созданный раньше модуль экрана, и сборка упадёт.
        val source = requireNotNull(property.containingFile)
        val dependencies = Dependencies(aggregating = true, source)
        file.writeTo(codeGenerator, dependencies)
        val indexFile = createIndexFile(
            names.module,
            routeEntry,
            uses,
        )
        indexFile.writeTo(codeGenerator, dependencies)
        ownScreens += IndexedScreen(module = names.module, routeEntry = routeEntry)
        ownDeclarations.add(routeEntry.declared)
        usedClasses += uses.map { used -> used.canonicalName }
    }
}
