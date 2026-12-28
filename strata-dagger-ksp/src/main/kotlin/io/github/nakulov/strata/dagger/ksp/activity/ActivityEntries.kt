package io.github.nakulov.strata.dagger.ksp.activity

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.squareup.kotlinpoet.ksp.writeTo
import io.github.nakulov.strata.dagger.ksp.code.createActivityIndexFile
import io.github.nakulov.strata.dagger.ksp.index.IndexedActivity
import io.github.nakulov.strata.dagger.ksp.symbol.StrataTypes

// Activity самого модуля: для каждого класса с @ActivityEntry создаёт граф и указатель.
internal class ActivityEntries(
    private val codeGenerator: CodeGenerator,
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
    private var unresolvedClasses = emptyList<KSClassDeclaration>()

    // Создаёт код объявлений этого прохода.
    fun processNew(resolver: Resolver) {
        val entries = resolver.getSymbolsWithAnnotation(StrataTypes.ACTIVITY_ENTRY)
            .filterIsInstance<KSClassDeclaration>()
            .associateWith { activity -> reader.read(activity) }
        entries.forEach { (activity, entry) -> entry?.let { ready -> generate(activity, ready) } }
        unresolvedClasses = entries.filterValues { entry -> entry == null }
            .keys
            .toList()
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
