package io.github.nakulov.strata.sample.list.detail.list.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.isSelected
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

    given(name = "пять элементов в низком окне") {
        val view = ItemListView(openItemIdSupplier = { null })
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

    given(name = "открыт второй элемент") {
        val view = ItemListView(openItemIdSupplier = { SECOND_ITEM })
        `when` {
            runComposeUiTest {
                setContent { view.Content(state = makeFiveItemsViewState(), actions = actions) }
                waitForIdle()
                then {
                    // onNode падает, если выбранных строк больше одной.
                    onNode(isSelected()).assertTextEquals(SECOND_ROW_TEXT)
                }
            }
        }
    }

    given(name = "открытого элемента нет") {
        val view = ItemListView(openItemIdSupplier = { null })
        `when` {
            runComposeUiTest {
                setContent { view.Content(state = makeFiveItemsViewState(), actions = actions) }
                waitForIdle()
                then {
                    onAllNodes(isSelected()).assertCountEquals(expectedSize = 0)
                }
            }
        }
    }
})
