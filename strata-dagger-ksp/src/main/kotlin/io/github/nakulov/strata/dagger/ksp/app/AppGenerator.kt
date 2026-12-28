package io.github.nakulov.strata.dagger.ksp.app

import com.google.devtools.ksp.getClassDeclarationByName
import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.AppStack
import io.github.nakulov.strata.dagger.ksp.code.StrataNames
import io.github.nakulov.strata.dagger.ksp.code.createAppFile
import io.github.nakulov.strata.dagger.ksp.container.findStrayScreens
import io.github.nakulov.strata.dagger.ksp.duplicate.findDuplicates
import io.github.nakulov.strata.dagger.ksp.index.IndexReader
import io.github.nakulov.strata.dagger.ksp.index.IndexedModules
import io.github.nakulov.strata.dagger.ksp.injected.UnusedClasses
import io.github.nakulov.strata.dagger.ksp.route.RouteEntry
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes

private const val APP_PLUGIN_OPTION = "strata.dagger.appPlugin"
private const val MISSING = "missing"
private const val APP_PLUGIN_MISSING =
    "@StrataApp — только в модуле приложения: подключи к нему плагин io.github.nakulov.strata.dagger.app"
private const val APP_MODULE_EXISTS =
    "StrataAppModule в этом пакете уже есть: перенеси компонент с @StrataApp в другой пакет"

// Создаёт StrataAppModule для компонента с @StrataApp.
internal class AppGenerator(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
    private val options: Map<String, String>,
    private val unusedClasses: UnusedClasses,
) {

    private val indexReader = IndexReader()

    // own — экраны, контракты и Activity самого приложения: их указатели созданы в этой же сборке, и KSP показал бы их
    // не сразу.
    fun generate(
        resolver: Resolver,
        apps: List<KSClassDeclaration>,
        own: IndexedModules,
    ) {
        if (options[APP_PLUGIN_OPTION] == MISSING) {
            // До чтения стеков: без плагина модуль, где объявлен стек, может быть не виден.
            apps.forEach { app -> logger.error(APP_PLUGIN_MISSING, app) }
        } else if (apps.isNotEmpty()) {
            generateApps(
                resolver,
                apps,
                own,
            )
        }
    }

    private fun generateApps(
        resolver: Resolver,
        apps: List<KSClassDeclaration>,
        own: IndexedModules,
    ) {
        val indexed = indexReader.read(resolver)
        val connected = indexed.copy(
            screens = indexed.screens - own.screens,
            contracts = indexed.contracts - own.contracts,
            activities = indexed.activities - own.activities,
        )
        val all = connected + own
        val stacks = createAppStacks(resolver, all)
        val messages = findAppDuplicates(connected, own) + findStackMessages(
            resolver,
            all,
            stacks,
        )
        // Исходников подключённых модулей здесь нет, поэтому ошибка — на компоненте. Компонентов несколько — на первом:
        // причина одна.
        messages.forEach { message -> logger.error(message, apps.first()) }
        unusedClasses.setConnected(
            apps.first(),
            connected.injected,
            connected.used,
        )
        apps.groupBy { app -> getPackage(app) }
            .forEach { (packageName, samePackage) ->
                val errors = findErrors(
                    resolver = resolver,
                    packageName = packageName,
                    apps = samePackage,
                    modules = all,
                )
                errors.forEach { error -> logger.error(error, samePackage.last()) }
                if (errors.isEmpty() && messages.isEmpty()) {
                    generateApp(
                        app = samePackage.first(),
                        packageName = packageName,
                        modules = all,
                        stacks = stacks,
                        isAndroid = resolver.getClassDeclarationByName(StrataTypes.ACTIVITY_FACTORIES) != null,
                    )
                }
            }
    }

    private fun findAppDuplicates(connected: IndexedModules, own: IndexedModules): List<String> {
        // Повтор внутри самого приложения уже показан на строке объявления.
        val ownDeclared = own.declared
            .distinctBy { declared -> declared.key }
        val allDeclared = connected.declared + ownDeclared
        return findDuplicates(allDeclared.sortedBy { declared -> declared.entry })
            .map { duplicate -> duplicate.message }
    }

    private fun findStackMessages(
        resolver: Resolver,
        all: IndexedModules,
        stacks: List<AppStack>,
    ): List<String> {
        val hiddenMessages = findHiddenStacks(resolver, stacks).map { stack ->
            "Стек ${stack.simpleName} — internal в подключённом модуле: приложение его не увидит, убери internal"
        }
        // Контейнер ищут среди экранов всего приложения: в стеке экрана его мог объявить другой модуль.
        val strayMessages = findStrayScreens(all.routeEntries).map { stray -> stray.message }
        return hiddenMessages + strayMessages
    }

    private fun findErrors(
        resolver: Resolver,
        packageName: String,
        apps: List<KSClassDeclaration>,
        modules: IndexedModules,
    ): List<String> {
        val existing = resolver.getClassDeclarationByName(name = "$packageName.${StrataNames.APP_MODULE}")
        return if (existing != null || apps.size > 1) {
            listOf(APP_MODULE_EXISTS)
        } else {
            findEmptyStackMessages(apps.first(), modules)
        }
    }

    // Стек просит сам компонент или Activity: ей нужен экран для startRoute.
    private fun findEmptyStackMessages(app: KSClassDeclaration, modules: IndexedModules): List<String> {
        val known = modules.routeEntries
            .map { routeEntry -> routeEntry.stack }
            .toSet() + StrataNames.mainStack
        val activityStacks = modules.activities
            .map { activity -> activity.stack }
            .filterNot { stack -> stack in known }
            .sorted()
        val emptyStacks = (findEmptyStacks(app, known) + activityStacks).distinct()
        return emptyStacks.map { stack ->
            val name = stack.simpleName
            "В $name нет экранов: добавь @ScreenEntry(stack = $name::class) или подключи модуль с ними"
        }
    }

    private fun generateApp(
        app: KSClassDeclaration,
        packageName: String,
        modules: IndexedModules,
        stacks: List<AppStack>,
        isAndroid: Boolean,
    ) {
        // Порядок — по имени: созданный код не зависит от порядка модулей в classpath.
        val file = createAppFile(
            packageName = packageName,
            stacks = stacks,
            contractModules = modules.contracts
                .map { contract -> contract.module }
                .sorted(),
            stacksByRoute = createStacksByRoute(modules.routeEntries),
            isAndroid = isAndroid,
        )
        // aggregating: новый экран, контракт или Activity меняет StrataAppModule, хотя сам компонент не правили.
        val source = requireNotNull(app.containingFile)
        file.writeTo(codeGenerator, Dependencies(aggregating = true, source))
    }

    private fun createStacksByRoute(screens: List<RouteEntry>): Map<String, List<String>> {
        return screens.sortedWith(compareBy({ screen -> screen.route }, { screen -> screen.stack }))
            .groupBy(
                keySelector = { screen ->
                    screen.route
                        .canonicalName
                },
                valueTransform = { screen ->
                    screen.stack
                        .canonicalName
                },
            )
    }

    private fun getPackage(app: KSClassDeclaration): String {
        val packageName = app.packageName
        return packageName.asString()
    }
}
