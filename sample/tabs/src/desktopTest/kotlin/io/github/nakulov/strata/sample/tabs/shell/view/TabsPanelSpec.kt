package io.github.nakulov.strata.sample.tabs.shell.view

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.tabs.note.router.NoteRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class TabsPanelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val tabConsumer = mockk<(Route) -> Unit>(relaxed = true)

    given(name = "у второй вкладки нет надписи") {
        `when` {
            runComposeUiTest {
                setContent {
                    TabsPanel(
                        tabs = makePanelTabs(),
                        activeTab = NoteRoute,
                        titles = makePanelTitles(),
                        tabConsumer = tabConsumer,
                    )
                }
                onNodeWithText(TITLED_TAB).performClick()
                waitForIdle()
                then {
                    onNodeWithText(TITLED_TAB).assertIsSelected()
                    onAllNodes(isSelectable()).assertCountEquals(expectedSize = 1)
                    verifySequence { tabConsumer(NoteRoute) }
                }
            }
        }
    }
})
