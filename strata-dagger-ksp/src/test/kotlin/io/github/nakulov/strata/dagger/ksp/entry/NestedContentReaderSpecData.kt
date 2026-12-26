package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.COMPILATION_ERROR
import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

// Первая строка кода случая в makeSourceCode.
private const val ENTRY_PLACE = "Source1.kt:16"
private const val PLAIN_ROUTE_CODE = "class CategoryRoute(val id: Long) : Route"
private const val NESTED_ENTRY_CODE = """
        @ScreenEntry
        internal val categoryEntry =
            createNestedScreenEntry<CategoryRoute, FilterViewModel, CategoryParams, SearchView, SearchViewModel>(
                paramsFunction = { route, filter -> CategoryParams(filter.title) },
            )
"""
private const val SCREEN_PARAMETERS =
    "parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>, params: CategoryParams"
private const val SCREEN_BASE =
    "InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(SearchViewModel::class, parts)"
private const val CUSTOM_ENTRY_CODE = """@ScreenEntry
        internal val categoryEntry =
            createCustomNestedScreenEntry<CategoryRoute, FilterViewModel, CategoryParams, CategoryScreen>(
                paramsFunction = { _, filter -> CategoryParams(filter.title) },
            )
"""

fun makeNestedScreen(): String {
    return makeNestedCode(
        code = """
        $PLAIN_ROUTE_CODE
        $NESTED_ENTRY_CODE""",
    )
}

fun makeResultNestedScreen(): String {
    return makeNestedCode(
        code = """
        class PickedItem : NavigationResult
        class CategoryRoute : ResultRoute<PickedItem>
        $NESTED_ENTRY_CODE""",
    )
}

fun makeAliasNestedScreen(): String {
    return makeNestedCode(
        code = """
        $PLAIN_ROUTE_CODE
        typealias AliasViewModel = FilterViewModel

        @ScreenEntry
        internal val categoryEntry =
            createNestedScreenEntry<CategoryRoute, AliasViewModel, CategoryParams, SearchView, SearchViewModel>(
                paramsFunction = { _, filter -> CategoryParams(filter.title) },
            )""",
    )
}

// Данные контейнера получает сам класс экрана.
fun makeCustomNestedScreen(): String {
    return makeNestedCode(
        code = """
        $PLAIN_ROUTE_CODE
        class CategoryScreen @Inject constructor($SCREEN_PARAMETERS) : $SCREEN_BASE

        $CUSTOM_ENTRY_CODE""",
    )
}

fun makeOtherViewNestedScreen(): String {
    return makeSourceCode(
        code = """@ScreenEntry
        internal val categoryEntry =
            createNestedScreenEntry<CategoryRoute, FilterViewModel, CategoryParams, OtherView, SearchViewModel>(
                paramsFunction = { _, filter -> CategoryParams(filter.title) },
            )
        $PLAIN_ROUTE_CODE
        class OtherViewState : ViewState
        class OtherView @Inject constructor() : StrataView<OtherViewState, NoEvents, NoActions>() {
            @Composable
            override fun Content(state: OtherViewState, actions: NoActions) = Unit
        }""",
    )
}

fun makeOtherViewNestedScreenError(): List<String> {
    return listOf(
        COMPILATION_ERROR,
        "$ENTRY_PLACE: OtherView не подходит к SearchViewModel: разные состояния — OtherViewState и SearchViewState",
    )
}

fun makeManualNestedScreen(): String {
    return makeSourceCode(
        code = """$CUSTOM_ENTRY_CODE
        $PLAIN_ROUTE_CODE
        class CategoryScreen($SCREEN_PARAMETERS) : $SCREEN_BASE""",
    )
}

fun makeManualNestedScreenError(): List<String> {
    return listOf(COMPILATION_ERROR, "$ENTRY_PLACE: Добавь @Inject конструктору CategoryScreen: экран создаёт Dagger")
}

private fun makeNestedCode(code: String): String {
    return makeSourceCode(
        code = """
        @Component(modules = [CategoryEntryModule::class])
        interface AppComponent {
            fun screens(): Set<ScreenFactory<*>>
        }
        $code""",
    )
}

// Ошибочным случаям хватает этого кода без компонента приложения: иначе к ошибке объявления добавилась бы ошибка
// Dagger о ненайденном модуле экрана. FilterViewModel без @Inject: её контейнер в этом коде не объявлен.
private fun makeSourceCode(code: String): String {
    return """
        package search

        import androidx.compose.runtime.Composable
        import dagger.Component
        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.navigation.*
        import io.github.nakulov.strata.navigation.screen.ScreenFactory
        import io.github.nakulov.strata.screen.news.*
        import io.github.nakulov.strata.screen.view.*
        import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
        import javax.inject.Inject
        import kotlinx.coroutines.flow.MutableStateFlow
        import kotlinx.coroutines.flow.StateFlow
        $code

        class CategoryParams(val title: String)

        class FilterViewModel : StrataViewModel<SearchViewState, NoEvents, NoActions, NoNavigationRouter>(
            features = emptyList(),
            eventClass = NoEvents::class,
        ) {
            val title = "title"
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }
        $VIEW_MODEL_CODE
    """
}
