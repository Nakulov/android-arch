package io.github.nakulov.strata.dagger.entry

import io.github.nakulov.strata.dagger.fixture.SearchRouter
import io.github.nakulov.strata.dagger.fixture.SearchView
import io.github.nakulov.strata.dagger.fixture.SearchViewModel
import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.dagger.screen.InjectedScreen
import io.github.nakulov.strata.dagger.screen.ScreenParts
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions

// Без @Inject: объявлению нужен только тип экрана, из Dagger экран здесь не создаётся.
class SearchScreen(
    parts: ScreenParts<SearchView, SearchViewModel, SearchRouter>,
) : InjectedScreen<SearchViewState, NoEvents, NoActions, SearchRouter, SearchViewModel>(SearchViewModel::class, parts)
