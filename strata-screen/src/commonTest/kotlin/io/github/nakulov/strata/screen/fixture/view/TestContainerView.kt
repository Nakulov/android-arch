package io.github.nakulov.strata.screen.fixture.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState
import io.github.nakulov.strata.screen.view.StrataContainerView

// Панель под вложенным экраном: он рисуется раньше неё и всё равно находит ViewModel контейнера.
class TestContainerView(
    private val events: ScreenTestEvents,
) : StrataContainerView<TestViewState, ScreenTestNews.Shown, ScreenTestActions>() {

    @Composable
    override fun Content(
        scope: ContainerScope,
        state: TestViewState,
        actions: ScreenTestActions,
    ) {
        Column {
            scope.Content()
            BasicText(text = CONTAINER_TAB_PREFIX + scope.activeStack)
            BasicText(
                text = SCREEN_SHOW_LABEL,
                modifier = Modifier.clickable { actions.emit(ScreenTestNews.Shown(count = state.count)) },
            )
            BasicText(
                text = CONTAINER_SELECT_LABEL,
                modifier = Modifier.clickable { actions.emit(createSelectSecondTab()) },
            )
            BasicText(
                text = SCREEN_OPEN_LABEL,
                modifier = Modifier.clickable { actions.emit(createOpenPicker()) },
            )
        }
    }

    override suspend fun onEvent(event: ScreenTestNews.Shown) {
        events.onEvent(event)
    }

    private fun createSelectSecondTab(): ScreenTestNews.Opened {
        return ScreenTestNews.Opened(command = NavigationCommand.SelectStack(stack = ScreenTestRoute.SecondTab))
    }

    private fun createOpenPicker(): ScreenTestNews.Opened {
        return ScreenTestNews.Opened(command = NavigationCommand.Push(route = ScreenTestRoute.Picker))
    }
}
