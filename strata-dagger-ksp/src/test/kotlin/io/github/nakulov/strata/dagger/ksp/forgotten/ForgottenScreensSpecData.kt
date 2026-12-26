package io.github.nakulov.strata.dagger.ksp.forgotten

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

private const val FORGOTTEN = "Экран SearchScreen не объявлен: добавь @ScreenEntry с " +
    "createCustomScreenEntry<…, SearchScreen>(). Если это базовый класс, сделай его abstract"
private const val PLAIN_ENTRY =
    "@ScreenEntry internal val searchEntry = createScreenEntry<SearchRoute, SearchView, SearchViewModel>()"
private const val PARAMETERS = "parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>"
private const val BASE =
    "InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(SearchViewModel::class, parts)"
private const val SCREEN = "class SearchScreen @Inject constructor($PARAMETERS) : $BASE"

private const val CONTAINER_PARAMETERS = "parts: ScreenParts<HomeView, SearchViewModel, SearchRouter>"
private const val CONTAINER_BASE =
    "InjectedContainerScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(" +
        "SearchViewModel::class, parts)"
private const val CONTAINER = "class HomeScreen @Inject constructor($CONTAINER_PARAMETERS) : $CONTAINER_BASE"

const val SCREENS_CODE = """// search.SearchScreen
package io.github.nakulov.strata.dagger.index

"""

const val CONTAINERS_CODE = """// search.HomeScreen
package io.github.nakulov.strata.dagger.index

"""

fun makeForgottenScreen(): String {
    return makeScreenCode(code = SCREEN)
}

fun makeForgottenScreenError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:11: $FORGOTTEN")
}

fun makeUnusedScreen(): String {
    return makeScreenCode(
        code = """$PLAIN_ENTRY
        $SCREEN""",
    )
}

fun makeUnusedScreenError(): List<String> {
    return listOf(COMPILATION_ERROR, "Source1.kt:12: $FORGOTTEN")
}

fun makeManualScreen(): String {
    return makeScreenCode(
        code = """$PLAIN_ENTRY
        class SearchScreen($PARAMETERS) : $BASE""",
    )
}

fun makeBaseScreen(): String {
    return makeScreenCode(
        code = """$PLAIN_ENTRY
        abstract class SearchScreen($PARAMETERS) : $BASE""",
    )
}

// ViewModel этого класса — параметр типа, а не класс.
fun makeOpenBaseScreen(): String {
    return makeScreenCode(
        code = """$PLAIN_ENTRY
        open class SearchScreen<VM : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>>
        @Inject constructor(
            viewModelClass: kotlin.reflect.KClass<VM>,
            parts: ScreenParts<SearchView, VM, SearchRouter>,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, VM>(viewModelClass, parts)""",
    )
}

fun makeRejectedScreen(): String {
    return makeScreenCode(
        code = """@ScreenEntry private val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()
        $SCREEN""",
    )
}

fun makeRejectedScreenError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:11: Объявление экрана не может быть private: сделай его internal",
    )
}

fun makeUnresolvedScreen(): String {
    return makeScreenCode(
        code = """$PLAIN_ENTRY
        class SearchScreen @Inject constructor(parts: ScreenParts<SearchView, MissingViewModel, SearchRouter>) :
            InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, MissingViewModel>(
                MissingViewModel::class,
                parts,
            )""",
    )
}

fun makeUnresolvedScreenError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:12: $FORGOTTEN",
        "e: [ksp] InjectProcessingStep was unable to process 'SearchScreen(io.github.nakulov.strata.dagger.screen." +
            "ScreenParts<search.SearchView,MissingViewModel,search.SearchRouter>)' because 'MissingViewModel' could " +
            "not be resolved.",
    )
}

fun makeDeclaredScreen(): String {
    return makeScreenCode(
        code = """@ScreenEntry internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()
        $SCREEN""",
    )
}

fun makeForgottenContainer(): String {
    return makeContainerCode(code = CONTAINER)
}

fun makeForgottenContainerError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "Source1.kt:14: Экран HomeScreen не объявлен: добавь @ScreenEntry с " +
            "createCustomContainerEntry<…, HomeScreen>(). Если это базовый класс, сделай его abstract",
    )
}

fun makeBaseContainer(): String {
    return makeContainerCode(
        code = """
        @ScreenEntry
        internal val homeEntry = createContainerEntry<HomeRoute, HomeStacks, HomeView, SearchViewModel>()
        abstract class HomeScreen($CONTAINER_PARAMETERS) : $CONTAINER_BASE""",
    )
}

fun makeDeclaredContainer(): String {
    return makeContainerCode(
        code = """
        @ScreenEntry internal val homeEntry = createCustomContainerEntry<HomeRoute, HomeStacks, HomeScreen>()
        $CONTAINER""",
    )
}

private fun makeContainerCode(code: String): String {
    return """
        package search

        import androidx.compose.runtime.Composable
        import io.github.nakulov.strata.dagger.container.*
        import io.github.nakulov.strata.dagger.entry.*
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

        class HomeStacks @Inject constructor() : ContainerStacks<HomeRoute> {
            override fun createStartRoutes(route: HomeRoute): List<Route> = listOf(SearchRoute)
        }

        class HomeView @Inject constructor() : StrataContainerView<SearchViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(scope: ContainerScope, state: SearchViewState, actions: NoActions) = Unit
        }
    """
}

private fun makeScreenCode(code: String): String {
    return """
        package search

        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.*

        $code
        $VIEW_MODEL_CODE
    """
}
