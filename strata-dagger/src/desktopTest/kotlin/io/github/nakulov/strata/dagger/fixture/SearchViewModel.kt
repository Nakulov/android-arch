package io.github.nakulov.strata.dagger.fixture

import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Без фич: проверяется, кто и когда создаёт части экрана, а не их логика.
class SearchViewModel(
    query: String,
) : StrataViewModel<SearchViewState, NoEvents, NoActions, SearchRouter>(
    features = emptyList(),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState(query = query))

    override val actions: NoActions = NoActions
}
