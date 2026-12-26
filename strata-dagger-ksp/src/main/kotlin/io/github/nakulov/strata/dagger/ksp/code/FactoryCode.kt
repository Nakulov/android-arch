package io.github.nakulov.strata.dagger.ksp.code

import com.squareup.kotlinpoet.CodeBlock
import io.github.nakulov.strata.dagger.ksp.entry.ScreenContent
import io.github.nakulov.strata.dagger.ksp.entry.ScreenEntryModel
import io.github.nakulov.strata.dagger.ksp.entry.ScreenKind

// Фабрика экрана: регистрация в навигации, а внутри — экран из компонента Dagger.
// «·» — пробел, на котором KotlinPoet не переносит строку, «⇥» и «⇤» — отступ.
internal fun createFactoryBody(entry: ScreenEntryModel): CodeBlock {
    val paramsArgument = if (entry.params == null) "" else createParams(entry.kind)
    val contentArgument = if (entry.kind is ScreenKind.Container) "scope" else ""
    val format = """
        |return·${createRegistration(entry)}
        |⇥%remember:M(
        |⇥key·=·%key:S,
        |componentSupplier·=·{·${EntryNames.COMPONENTS}.${EntryNames.CREATE}($paramsArgument)·},
        |screenFunction·=·{·component·->·${createScreen(entry.content)}·},
        |⇤).Content($contentArgument)
        |⇤}
    """.trimMargin()
    return CodeBlock.builder()
        .addNamed(format, createArguments(entry))
        .build()
}

// ViewModel контейнера экран внутри него берёт из хранилища контейнера: компонент Dagger о ней не знает.
private fun createParams(kind: ScreenKind): String {
    return when (kind) {
        is ScreenKind.Plain, is ScreenKind.Container -> "%entry:M.paramsFunction(route)"

        is ScreenKind.Nested ->
            "%entry:M.paramsFunction(route,·parent.%requireViewModel:M<%containerViewModel:T>())"
    }
}

private fun createRegistration(entry: ScreenEntryModel): String {
    // Тип результата компилятор выводит сам: из ResultRoute<…> маршрута.
    val resultArgument = if (entry.isResultRoute) ",·_" else ""
    val types = "<%route:T$resultArgument>"
    val screen = "%screen:M$types(%entry:M.presentation,·%entry:M.transitions)"
    return when (entry.kind) {
        is ScreenKind.Plain -> "$screen·{·route·->"

        is ScreenKind.Nested -> "$screen·{·route,·parent·->"

        is ScreenKind.Container -> """
            |%container:M$types(
            |⇥stacksFunction·=·{·route·->·${EntryNames.STACKS}.createStartRoutes(route)·},
            |stackBack·=·%entry:M.stackBack,
            |transitions·=·%entry:M.transitions,
            |⇤)·{·route,·scope·->
        """.trimMargin()
    }
}

// Свой класс экрана Dagger создаёт сам, остальные собирает из частей библиотека.
private fun createScreen(content: ScreenContent): String {
    return when (content) {
        is ScreenContent.Parts -> "%plainScreen:M(%viewModel:T::class,·component.${EntryNames.PARTS}())"
        is ScreenContent.Custom -> "component.${EntryNames.SCREEN}()"
    }
}

private fun createArguments(entry: ScreenEntryModel): Map<String, Any> {
    val property = entry.property
    val kind = entry.kind
    val plainScreen = if (kind is ScreenKind.Container) {
        StrataNames.createPlainContainerScreen
    } else {
        StrataNames.plainScreen
    }
    val nestedArguments = if (kind is ScreenKind.Nested) {
        mapOf("containerViewModel" to kind.containerViewModel)
    } else {
        emptyMap()
    }
    return nestedArguments + mapOf(
        "screen" to StrataNames.screen,
        "container" to StrataNames.container,
        "route" to entry.route,
        "entry" to property,
        "remember" to StrataNames.rememberInjectedScreen,
        "requireViewModel" to StrataNames.requireViewModel,
        "key" to property.canonicalName,
        "plainScreen" to plainScreen,
        "viewModel" to entry.viewModel,
    )
}
