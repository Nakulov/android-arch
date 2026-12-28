package io.github.nakulov.strata.dagger.ksp.injected

import io.github.nakulov.strata.dagger.ksp.VIEW_MODEL_CODE

const val VIEW_MODEL_INDEX_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import kotlin.OptIn

@InjectedIndex(
  name = "search.SearchViewModel",
  viewModel = "",
)
public object search_SearchViewModel
"""

const val SCREEN_INDEX_CODE = """@file:OptIn(StrataDaggerGeneratedApi::class)

package io.github.nakulov.strata.dagger.index

import io.github.nakulov.strata.dagger.StrataDaggerGeneratedApi
import kotlin.OptIn

@InjectedIndex(
  name = "search.SearchScreen",
  viewModel = "search.SearchViewModel",
)
public object search_SearchScreen
"""

fun makeDeclaredScreen(): String {
    return """
        package search

        import io.github.nakulov.strata.dagger.entry.*
        import io.github.nakulov.strata.dagger.screen.*
        import io.github.nakulov.strata.screen.news.NoEvents
        import io.github.nakulov.strata.screen.view.NoActions
        import javax.inject.Inject

        @ScreenEntry internal val searchEntry = createCustomScreenEntry<SearchRoute, SearchScreen>()

        class SearchScreen @Inject constructor(
            parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
        ) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(
            SearchViewModel::class,
            parts,
        )
        $VIEW_MODEL_CODE
    """
}
