package io.github.nakulov.strata.sample.list.detail.list.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class ItemListViewSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val actions = mockk<ItemListActions>(relaxUnitFun = true)
    val view = ItemListView()

    given(name = "пять элементов в низком окне") {
        `when` {
            runComposeUiTest {
                setContent {
                    Box(modifier = Modifier.size(width = LOW_WINDOW_WIDTH.dp, height = LOW_WINDOW_HEIGHT.dp)) {
                        view.Content(state = makeFiveItemsViewState(), actions = actions)
                    }
                }
                onNodeWithText(LAST_ITEM_TEXT).performScrollTo()
                    .performClick()
                waitForIdle()
                then {
                    verifySequence { actions.openItem(id = FIFTH_ITEM) }
                }
            }
        }
    }
})
