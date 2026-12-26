package io.github.nakulov.strata.dagger.graph.overview

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.dagger.graph.ResultsSession
import io.github.nakulov.strata.dagger.graph.VIEW_PART
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataContainerView
import javax.inject.Inject

// Заголовок контейнера, под ним — экран активного стека.
class OverviewView
@Inject constructor(
    session: ResultsSession,
) : StrataContainerView<SearchViewState, NoEvents, NoActions>() {

    init {
        session.addPart(VIEW_PART)
    }

    @Composable
    override fun Content(
        scope: ContainerScope,
        state: SearchViewState,
        actions: NoActions,
    ) {
        Column {
            BasicText(text = state.query)
            scope.Content()
        }
    }
}
