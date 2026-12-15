package io.github.nakulov.strata.sample.app.desktop

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.sample.app.desktop.navigation.DemoResult
import io.github.nakulov.strata.sample.app.desktop.navigation.DemoRoute
import io.kotest.core.spec.style.BehaviorSpec

@OptIn(ExperimentalTestApi::class)
class DemoAppSpec : BehaviorSpec({
    given(name = "демо навигации") {
        `when` {
            runComposeUiTest {
                setContent { DemoApp() }
                onNodeWithText(OPEN_ITEM).performClick()
                onNodeWithText(BACK).performClick()
                onNodeWithText(OPEN_PICKER).performClick()
                onNodeWithText(PICK).performClick()
                onNodeWithText(TAKE_RESULT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(ITEM_TITLE).assertDoesNotExist()
                    onNodeWithText(PICK).assertDoesNotExist()
                    onNodeWithText(TAKEN_RESULT).assertExists()
                }
            }
        }
    }

    given(name = "пункт «Пример: вкладки»") {
        `when` {
            runComposeUiTest {
                setContent { DemoApp() }
                onNodeWithText(OPEN_TABS_SAMPLE).performClick()
                waitForIdle()
                then {
                    onNodeWithText(FIRST_TAB).assertExists()
                }
            }
        }
    }

    given(name = "пункт «Пример: мастер»") {
        `when` {
            runComposeUiTest {
                setContent { DemoApp() }
                onNodeWithText(OPEN_WIZARD_SAMPLE).performClick()
                waitForIdle()
                then {
                    onNodeWithText(FIRST_STEP).assertExists()
                }
            }
        }
    }

    given(name = "пункт «Пример: между модулями»") {
        `when` {
            runComposeUiTest {
                setContent { DemoApp() }
                onNodeWithText(OPEN_MODULES_SAMPLE).performClick()
                onNodeWithText(OPEN_COLOR_PICKER).performClick()
                onNodeWithText(PICK_GREEN).performClick()
                waitForIdle()
                then {
                    onNodeWithText(GREEN_SELECTED).assertExists()
                }
            }
        }
    }

    // Маршрут и результат попадают в сохранённое дерево: образец ловит смену формата.
    withJson {
        shouldDecodeTest(resource = ITEM_ROUTE_RESOURCE, expected = DemoRoute.Item(id = ITEM_ID))
        shouldEncodeTest(value = DemoRoute.Item(id = ITEM_ID), resource = ITEM_ROUTE_RESOURCE)
        shouldDecodeTest(resource = PICKED_RESULT_RESOURCE, expected = DemoResult(id = PICKED_ID))
        shouldEncodeTest(value = DemoResult(id = PICKED_ID), resource = PICKED_RESULT_RESOURCE)
    }
})
