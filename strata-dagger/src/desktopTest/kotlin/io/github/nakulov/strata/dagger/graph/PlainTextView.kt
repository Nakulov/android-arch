package io.github.nakulov.strata.dagger.graph

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import io.github.nakulov.strata.dagger.fixture.SearchViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

// Показывает текст состояния и никому не сообщает, что создана.
class PlainTextView
@Inject constructor() : StrataView<SearchViewState, NoEvents, NoActions>() {

    @Composable
    override fun Content(state: SearchViewState, actions: NoActions) {
        BasicText(text = state.query)
    }
}
