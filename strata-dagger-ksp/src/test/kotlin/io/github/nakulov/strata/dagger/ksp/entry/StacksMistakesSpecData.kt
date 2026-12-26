package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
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
        class HomeScreen(parts: ScreenParts<HomeView, SearchViewModel, SearchRouter>) :
            InjectedContainerScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(
                SearchViewModel::class,
                parts,
            )""",
    )
}

fun makeMistakenContainerErrors(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        NO_STACKS_INJECT_ERROR,
        "$ENTRY_PLACE: Добавь @Inject конструктору HomeScreen: экран создаёт Dagger",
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

        class HomeView @Inject constructor() : StrataContainerView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(scope: ContainerScope, state: SearchViewState, actions: NoActions) = Unit
        }
    """
}
