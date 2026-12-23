package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.MemberName

// Фабрика внутри созданного компонента.
internal const val FACTORY = "Factory"

// Параметр, через который созданный модуль получает эту фабрику.
internal const val COMPONENTS = "components"

// Функции созданных компонентов и их фабрик: объявляются в одном файле созданного кода, вызываются в другом.
internal const val CREATE = "create"
internal const val PARTS = "parts"
internal const val ROUTER = "router"

// Аннотация модуля, который объявляет созданный компонент.
internal const val SUBCOMPONENTS_FORMAT = "subcomponents = [%T::class]"

// Имена созданных классов — из имени объявления: `searchEntry` → `SearchEntryModule`.
internal class EntryNames(
    private val property: MemberName,
) {

    val module = ClassName(property.packageName, "${prefix}Module")
    val bindings = ClassName(property.packageName, "${prefix}Bindings")
    val component = ClassName(property.packageName, "${prefix}Component")
    val componentFactory: ClassName = component.nestedClass(FACTORY)
    val routerComponent = ClassName(property.packageName, "${prefix}RouterComponent")
    val routerComponentFactory: ClassName = routerComponent.nestedClass(FACTORY)
    val routerBindings = ClassName(property.packageName, "${prefix}RouterBindings")

    // Без поля хранения: свойства выше читают prefix уже при инициализации.
    private val prefix: String
        get() = property.simpleName
            .replaceFirstChar { char -> char.uppercase() }
}
