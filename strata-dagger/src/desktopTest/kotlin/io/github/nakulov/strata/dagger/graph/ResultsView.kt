package io.github.nakulov.strata.dagger.graph

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

// Показывает запрос из params.
class ResultsView
@Inject constructor(
    session: ResultsSession,
) : StrataView<SearchViewState, NoEvents, NoActions>() {

    init {
        session.addPart(VIEW_PART)
    }

    @Composable
    override fun Content(state: SearchViewState, actions: NoActions) {
        BasicText(text = state.query)
    }
}
