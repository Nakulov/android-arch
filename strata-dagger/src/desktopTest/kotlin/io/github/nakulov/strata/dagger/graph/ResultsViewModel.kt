package io.github.nakulov.strata.dagger.graph

import io.github.nakulov.strata.dagger.fixture.SearchParams
import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class ResultsViewModel
@Inject constructor(
    params: SearchParams,
    session: ResultsSession,
) : StrataViewModel<SearchViewState, NoEvents, NoActions, ResultsRouter>(
    features = emptyList(),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState(query = params.query))

    override val actions: NoActions = NoActions

    init {
        session.addPart(VIEW_MODEL_PART)
    }
}
