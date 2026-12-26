package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.MemberName

// Имена созданных классов — из имени объявления: `searchEntry` → `SearchEntryModule`.
internal class EntryNames(
    property: MemberName,
) {

    companion object {

        // Фабрика внутри созданного компонента.
        const val FACTORY = "Factory"

        // Параметр, через который созданный модуль получает эту фабрику.
        const val COMPONENTS = "components"

        // Параметр, через который модуль контейнера получает его стеки.
        const val STACKS = "stacks"

        // Функции созданных компонентов и их фабрик: объявляются в одном файле созданного кода, вызываются в другом.
        const val CREATE = "create"
        const val PARTS = "parts"
        const val SCREEN = "screen"
        const val ROUTER = "router"

        // Аннотация модуля, который объявляет созданный компонент.
        const val SUBCOMPONENTS_FORMAT = "subcomponents = [%T::class]"
    }

    val module: ClassName = property.createClassName(suffix = "Module")
    val bindings: ClassName = property.createClassName(suffix = "Bindings")
    val component: ClassName = property.createClassName(suffix = "Component")
    val componentFactory: ClassName = component.nestedClass(FACTORY)
    val routerComponent: ClassName = property.createClassName(suffix = "RouterComponent")
    val routerComponentFactory: ClassName = routerComponent.nestedClass(FACTORY)
    val routerBindings: ClassName = property.createClassName(suffix = "RouterBindings")
}
