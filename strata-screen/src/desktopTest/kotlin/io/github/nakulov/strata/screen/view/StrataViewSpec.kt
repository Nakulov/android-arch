package io.github.nakulov.strata.screen.view

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.view.SCREEN_SHOW_LABEL
import io.github.nakulov.strata.screen.fixture.view.TestView
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestActions
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class StrataViewSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // StrataView.collectEvents собирает на Dispatchers.Main.immediate: на десктопе Main нет, подмена — до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val events = mockk<ScreenTestEvents>(relaxUnitFun = true)
    val actions = mockk<ScreenTestActions>(relaxUnitFun = true)
    val view = TestView(events)

    given(name = "View рисует состояние, показывает событие и передаёт действие") {
        val viewState = MutableStateFlow(TestViewState(count = VIEW_SHOWN_COUNT))
        val viewEvents = flowOf(ScreenTestNews.Shown(count = VIEW_SHOWN_COUNT))
        `when` {
            runComposeUiTest {
                setContent {
                    view.Render(
                        viewState = viewState,
                        events = viewEvents,
                        actions = actions,
                    )
                }
                onNodeWithText(VIEW_SHOWN_TEXT).assertExists()
                onNodeWithText(SCREEN_SHOW_LABEL).performClick()
            }
            then {
                verifySequence { events.onEvent(ScreenTestNews.Shown(count = VIEW_SHOWN_COUNT)) }
                verifySequence { actions.emit(ScreenTestNews.Shown(count = VIEW_SHOWN_COUNT)) }
            }
        }
    }
})
