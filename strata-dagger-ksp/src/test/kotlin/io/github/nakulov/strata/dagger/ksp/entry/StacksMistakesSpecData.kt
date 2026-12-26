package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.CONTAINER_BASE
import io.github.nakulov.strata.dagger.ksp.CONTAINER_PARTS
import io.github.nakulov.strata.dagger.ksp.HOME_VIEW_CODE
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

// Первая строка кода случая в makeContainerCode.
private const val ENTRY_PLACE = "Source1.kt:15"
private const val NO_STACKS_INJECT_ERROR =
    "$ENTRY_PLACE: Добавь @Inject конструктору HomeStacks: стеки создаёт Dagger"
private const val PLAIN_ENTRY =
    "@ScreenEntry internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, SearchViewModel>()"
private const val CUSTOM_ENTRY =
    "@ScreenEntry internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()"
private const val MANUAL_STACKS = "class HomeStacks : HomeStacksBase()"

fun makeManualStacks(): String {
    return makeContainerCode(
        code = """$PLAIN_ENTRY
        $MANUAL_STACKS""",
    )
}

fun makeManualStacksError(): List<String> {
    return listOf(COMPILATION_ERROR, NO_STACKS_INJECT_ERROR)
}

fun makeScopedStacks(): String {
    return makeContainerCode(
        code = """$PLAIN_ENTRY
        @ScreenScope class HomeStacks @Inject constructor() : HomeStacksBase()""",
    )
}

fun makeScopedStacksError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: Убери @ScreenScope с HomeStacks: стеки нужны раньше, чем создан экран",
    )
}

fun makeMistakenContainer(): String {
    return makeContainerCode(
        code = """$CUSTOM_ENTRY
        $MANUAL_STACKS
        class HomeScreen($CONTAINER_PARTS) : $CONTAINER_BASE""",
    )
}

fun makeMistakenContainerErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        NO_STACKS_INJECT_ERROR,
        "$ENTRY_PLACE: Добавь @Inject конструктору HomeScreen: экран создаёт Dagger",
    )
}

fun makeOtherRouteStacks(): String {
    return makeContainerCode(
        code = """$PLAIN_ENTRY
        class OtherRoute : Route
        class HomeStacks @Inject constructor() : ContainerStacks<OtherRoute> {
            override fun createStartRoutes(route: OtherRoute): List<Route> = listOf(SearchRoute)
        }""",
    )
}

// Первая ошибка — в созданном коде: Strata не нашла своих ошибок и создала его.
fun makeOtherRouteStacksErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "kotlin/search/HomeEntryModule.kt:30:58 Argument type mismatch: actual type is 'HomeRoute', but " +
            "'OtherRoute' was expected.",
        "$ENTRY_PLACE:79 Type argument is not within its bounds: type parameter 'S (of fun <R : Route, " +
            "S : ContainerStacks<R>, V : StrataContainerView<*, *, *>, VM : StrataViewModel<*, *, *, *>> " +
            "createContainerEntry)' must be subtype of 'ContainerStacks<HomeRoute>', but actual: 'HomeStacks'.",
    )
}

// Dagger проверяет граф целиком, поэтому здесь компонент приложения нужен.
fun makeMissingSourceStacks(): String {
    return makeContainerCode(
        code = """$PLAIN_ENTRY
        interface RouteSource
        class HomeStacks @Inject constructor(private val source: RouteSource) : HomeStacksBase()

        @dagger.Component(modules = [HomeEntryModule::class])
        interface AppComponent {
            fun screens(): Set<io.github.nakulov.strata.navigation.screen.ScreenFactory<*>>
        }""",
    )
}

fun makeMissingSourceStacksError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:20: [Dagger/MissingBinding] search.RouteSource cannot be provided without an " +
            "@Provides-annotated method.",
    )
}

// Без компонента приложения: иначе к ошибке объявления добавилась бы ошибка Dagger о ненайденном модуле экрана.
private fun makeContainerCode(code: String): String {
    return """
        package search

        import androidx.compose.runtime.Composable
        import io.github.nakulov.strata.dagger.container.*
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.scope.ScreenScope
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.navigation.Route
        import io.github.nakulov.strata.navigation.screen.ContainerScope
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.*
        $code
        $VIEW_MODEL_CODE

        class HomeRoute : Route

        abstract class HomeStacksBase : ContainerStacks<HomeRoute> {
            override fun createStartRoutes(route: HomeRoute): List<Route> = listOf(SearchRoute)
        }
        $HOME_VIEW_CODE
    """
}
