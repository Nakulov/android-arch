package io.github.nakulov.strata.screen.fixture.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState
import io.github.nakulov.strata.screen.news.ScreenNews
import io.github.nakulov.strata.screen.view.StrataView

class TestView(
    private val events: ScreenTestEvents,
) : StrataView<TestViewState, ScreenTestNews.Shown, ScreenTestActions>() {

    @Composable
    override fun Content(state: TestViewState, actions: ScreenTestActions) {
        // Как поле ввода: значение берётся из состояния один раз, в первом кадре.
        val firstCount = remember { state.count }
        Column {
            BasicText(text = SCREEN_FIRST_COUNT_PREFIX + firstCount)
            BasicText(text = SCREEN_COUNT_PREFIX + state.count)
            BasicText(
                text = SCREEN_SHOW_LABEL,
                modifier = Modifier.clickable { actions.emit(ScreenTestNews.Shown(count = state.count)) },
            )
            BasicText(
                text = SCREEN_OPEN_LABEL,
                modifier = Modifier.clickable { actions.emit(createOpenPicker()) },
            )
            BasicText(
                text = SCREEN_NEXT_LABEL,
                modifier = Modifier.clickable { actions.emit(createOpenNext()) },
            )
        }
    }

    override suspend fun onEvent(event: ScreenTestNews.Shown) {
        events.onEvent(event)
    }

    private fun createOpenPicker(): ScreenNews {
        return ScreenTestNews.Opened(command = NavigationCommand.Push(route = ScreenTestRoute.Picker))
    }

    private fun createOpenNext(): ScreenNews {
        return ScreenTestNews.Opened(command = NavigationCommand.Push(route = ScreenTestRoute.Next))
    }
}
