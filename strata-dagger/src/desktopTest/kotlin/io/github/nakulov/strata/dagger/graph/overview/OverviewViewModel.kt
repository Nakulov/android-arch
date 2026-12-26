package io.github.nakulov.strata.dagger.graph.overview

import io.github.nakulov.strata.dagger.entry.OVERVIEW_SUMMARY
import io.github.nakulov.strata.dagger.entry.OVERVIEW_TITLE
import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.dagger.graph.ResultsRouter
import io.github.nakulov.strata.dagger.graph.ResultsSession
import io.github.nakulov.strata.dagger.graph.VIEW_MODEL_PART
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class OverviewViewModel
@Inject constructor(
    session: ResultsSession,
) : StrataViewModel<SearchViewState, NoEvents, NoActions, ResultsRouter>(
    features = emptyList(),
    eventClass = NoEvents::class,
) {

    val summary = OVERVIEW_SUMMARY

    override val viewState: StateFlow<SearchViewState> = MutableStateFlow(SearchViewState(query = OVERVIEW_TITLE))

    override val actions: NoActions = NoActions

    init {
        session.addPart(VIEW_MODEL_PART)
    }
}
