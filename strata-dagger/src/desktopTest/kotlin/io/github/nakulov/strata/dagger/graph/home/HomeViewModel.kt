package io.github.nakulov.strata.dagger.graph.home

import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class HomeViewModel
@Inject constructor() : StrataViewModel<SearchViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = emptyList(),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState(query = "Поиск"))

    override val actions: NoActions = NoActions
}
