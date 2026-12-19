package io.github.nakulov.strata.screen.fixture.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.screen.fixture.viewmodel.NoNavigationActions
import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

class NoNavigationView(
    private val nextCount: Int,
) : StrataView<TestViewState, NoEvents, NoNavigationActions>() {

    @Composable
    override fun Content(state: TestViewState, actions: NoNavigationActions) {
        BasicText(
            text = SCREEN_COUNT_PREFIX + state.count,
            modifier = Modifier.clickable { actions.changeCount(nextCount) },
        )
    }
}
