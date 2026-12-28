package io.github.nakulov.strata.dagger.ksp.activity

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.createActivityIndexFile
import io.github.nakulov.strata.dagger.ksp.index.IndexedActivity
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes
import io.github.nakulov.strata.dagger.ksp.symbol.findChildClasses
import io.github.nakulov.strata.dagger.ksp.symbol.hasAnnotation

// Activity самого модуля: для каждого класса с @ActivityEntry создаёт граф и указатель.
internal class ActivityEntries(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
) {

    val activities: Set<IndexedActivity>
        get() = ownActivities

    // Полные имена классов, из которых собраны Activity.
    val usedClasses: Set<String>
        get() = ownUsedClasses

    // Классы последнего прохода, у которых один из типов ещё не найден: KSP покажет их на следующем.
    val unresolved: List<KSClassDeclaration>
        get() = unresolvedClasses

    private val reader = ActivityEntryReader()
    private val ownActivities = mutableSetOf<IndexedActivity>()
    private val ownUsedClasses = mutableSetOf<String>()
    private val forgottenActivities = mutableSetOf<ClassName>()
    private var unresolvedClasses = emptyList<KSClassDeclaration>()

    // Создаёт код объявлений этого прохода.
    fun processNew(resolver: Resolver) {
        val readings = resolver.getSymbolsWithAnnotation(StrataTypes.ACTIVITY_ENTRY)
            .filterIsInstance<KSClassDeclaration>()
            .associateWith { activity -> reader.read(activity) }
        readings.forEach { (activity, reading) -> applyReading(activity, reading) }
        unresolvedClasses = readings.filterValues { reading -> reading == ActivityReading.Unresolved }
            .keys
            .toList()
        reportForgotten(resolver)
    }

    private fun applyReading(activity: KSClassDeclaration, reading: ActivityReading) {
        when (reading) {
            is ActivityReading.Ready -> generate(activity, reading.entry)
            is ActivityReading.Rejected -> reading.messages.forEach { message -> logger.error(message, activity) }
            is ActivityReading.Unresolved -> Unit
        }
    }

    // Каждую Activity — один раз: базовый класс мог создать другой процессор, поэтому ищем в каждом проходе.
    private fun reportForgotten(resolver: Resolver) {
        resolver.findChildClasses(StrataTypes.INJECTED_ACTIVITY)
            .filterNot { activity -> activity.hasAnnotation(StrataTypes.ACTIVITY_ENTRY) }
            .filter { activity -> forgottenActivities.add(activity.toClassName()) }
            .forEach { activity ->
                val name = activity.simpleName
                val message = "Добавь @ActivityEntry классу ${name.asString()}: части Activity создаёт Dagger"
                logger.error(message, activity)
            }
    }

    private fun generate(activity: KSClassDeclaration, entry: ActivityEntryModel) {
        // aggregating — как у модуля экрана: иначе после правки одного @Component Dagger не увидит созданный модуль.
        val source = requireNotNull(activity.containingFile)
        val dependencies = Dependencies(aggregating = true, source)
        val names = ActivityNames(entry.activity)
        val indexFile = createActivityIndexFile(
            module = names.module,
            activity = entry.activity,
            stack = entry.stack,
            uses = listOf(entry.viewModel),
        )
        createActivityFile(entry, names).writeTo(codeGenerator, dependencies)
        indexFile.writeTo(codeGenerator, dependencies)
        val viewModel = entry.viewModel
        ownUsedClasses += viewModel.canonicalName
        ownActivities += IndexedActivity(
            module = names.module,
            activity = entry.activity
                .reflectionName(),
            stack = entry.stack,
        )
    }
}
