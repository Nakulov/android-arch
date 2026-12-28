package io.github.nakulov.strata.dagger.ksp.activity

import com.squareup.kotlinpoet.ClassName
import io.github.nakulov.strata.dagger.ksp.code.EntryNames

// Имена созданных классов — из имени Activity: `SearchActivity` → `SearchActivityEntryModule`. Слово Entry — как у
// экранов: по нему созданный код исключают из покрытия.
internal class ActivityNames(
    private val activity: ClassName,
) {

    val module: ClassName = createName(suffix = "EntryModule")
    val bindings: ClassName = createName(suffix = "EntryBindings")
    val component: ClassName = createName(suffix = "EntryComponent")
    val componentFactory: ClassName = component.nestedClass(EntryNames.FACTORY)
    val partsBindings: ClassName = createName(suffix = "PartsEntryBindings")
    val routerComponent: ClassName = createName(suffix = "RouterEntryComponent")
    val routerComponentFactory: ClassName = routerComponent.nestedClass(EntryNames.FACTORY)
    val viewComponent: ClassName = createName(suffix = "ViewEntryComponent")
    val viewComponentFactory: ClassName = viewComponent.nestedClass(EntryNames.FACTORY)

    private fun createName(suffix: String): ClassName {
        val names = activity.simpleNames
        return ClassName(activity.packageName, names.joinToString(separator = "") + suffix)
    }
}
