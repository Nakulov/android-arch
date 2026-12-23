package io.github.nakulov.strata.dagger.fixture

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView

class SearchView : StrataView<SearchViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(state: SearchViewState, actions: NoActions) {
        BasicText(text = state.query)
    }
}
