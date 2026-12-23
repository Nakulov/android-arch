package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.MemberName

// Фабрика внутри созданного компонента.
internal const val FACTORY = "Factory"

// Параметр, через который созданный модуль получает эту фабрику.
internal const val COMPONENTS = "components"

// Имена созданных классов — из имени объявления: `searchEntry` → `SearchEntryModule`.
internal class EntryNames(
    property: MemberName,
) {

    private val prefix = property.simpleName
        .replaceFirstChar { char -> char.uppercase() }

    val module = ClassName(property.packageName, "${prefix}Module")
    val bindings = ClassName(property.packageName, "${prefix}Bindings")
    val component = ClassName(property.packageName, "${prefix}Component")
    val componentFactory: ClassName = component.nestedClass(FACTORY)
    val routerComponent = ClassName(property.packageName, "${prefix}RouterComponent")
    val routerComponentFactory: ClassName = routerComponent.nestedClass(FACTORY)
    val routerBindings = ClassName(property.packageName, "${prefix}RouterBindings")
}
