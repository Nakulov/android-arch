package io.github.nakulov.strata.dagger.ksp.activity

import com.squareup.kotlinpoet.ClassName

// Имена созданных классов — из имени Activity: `SearchActivity` → `SearchActivityEntryModule`. Слово Entry — как у
// экранов: по нему созданный код исключают из покрытия.
internal class ActivityNames(
    private val activity: ClassName,
) {

    val module: ClassName = createName(suffix = "EntryModule")
    val bindings: ClassName = createName(suffix = "EntryBindings")
    val component: ClassName = createName(suffix = "EntryComponent")
    val partsBindings: ClassName = createName(suffix = "PartsEntryBindings")
    val routerComponent: ClassName = createName(suffix = "RouterEntryComponent")
    val viewComponent: ClassName = createName(suffix = "ViewEntryComponent")

    private fun createName(suffix: String): ClassName {
        val names = activity.simpleNames
        return ClassName(activity.packageName, names.joinToString(separator = "") + suffix)
    }
}
