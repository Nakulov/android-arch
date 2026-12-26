package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

private const val PLAIN_ROUTE_CODE = "class CategoryRoute(val id: Long) : Route"
private const val NESTED_ENTRY_CODE = """
        @ScreenEntry
        internal val categoryEntry =
            createNestedScreenEntry<CategoryRoute, FilterViewModel, CategoryParams, SearchView, SearchViewModel>(
                paramsFunction = { route, filter -> CategoryParams(filter.title) },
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

        class CategoryScreen @Inject constructor(
            parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
            params: CategoryParams,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(
            SearchViewModel::class,
            parts,
        )

        @ScreenEntry
        internal val categoryEntry =
            createCustomNestedScreenEntry<CategoryRoute, FilterViewModel, CategoryParams, CategoryScreen>(
                paramsFunction = { _, filter -> CategoryParams(filter.title) },
            )""",
    )
}

// FilterViewModel без @Inject: её контейнер в этом коде не объявлен.
private fun makeNestedCode(code: String): String {
    return """
        package search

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

        class CategoryParams(val title: String)

        class FilterViewModel : StrataViewModel<SearchViewState, NoEvents, NoActions, NoNavigationRouter>(
            features = emptyList(),
            eventClass = NoEvents::class,
        ) {
            val title = "title"
            override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState())
            override val actions: NoActions = NoActions
        }

        @Component(modules = [CategoryEntryModule::class])
        interface AppComponent {
            fun screens(): Set<ScreenFactory<*>>
        }
        $code
        $VIEW_MODEL_CODE
    """
}
