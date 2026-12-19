package io.github.nakulov.strata.sample.app.desktop

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.sample.app.desktop.navigation.DemoResult
import io.github.nakulov.strata.sample.app.desktop.navigation.DemoRoute
import io.github.nakulov.strata.sample.app.desktop.navigation.createDemoScreens
import io.github.nakulov.strata.sample.windows.main.router.WindowOpener
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class)
class DemoAppSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: окна в этих случаях не открываются.
    val opener = mockk<WindowOpener>()
    val screens = createDemoScreens(opener, mockk<StrataNavigationLogger>(relaxUnitFun = true))

    given(name = "демо навигации") {
        `when` {
            runComposeUiTest {
                setContent { DemoApp(screens) }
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
                setContent { DemoApp(screens) }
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
                setContent { DemoApp(screens) }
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
                setContent { DemoApp(screens) }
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

    given(name = "пункт «Пример: sheet»") {
        `when` {
            runComposeUiTest {
                setContent { DemoApp(screens) }
                onNodeWithText(OPEN_SHEET_SAMPLE).performClick()
                onNodeWithText(OPEN_SHEET).performClick()
                onNodeWithText(SHEET_FINISH).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SHEET_FINISH).assertDoesNotExist()
                    onNodeWithText(SHEET_RESULT).assertExists()
                }
            }
        }
    }

    given(name = "пункт «Пример: список и деталь»") {
        `when` {
            runComposeUiTest {
                setContent { DemoApp(screens) }
                onNodeWithText(OPEN_LIST_DETAIL_SAMPLE).performClick()
                waitForIdle()
                onNodeWithText(OPEN_FIRST_ITEM).performClick()
                waitForIdle()
                then {
                    onNodeWithText(OPEN_FIRST_ITEM).assertExists()
                    onNodeWithText(OPENED_ITEM).assertExists()
                }
            }
        }
    }

    given(name = "пункт «Пример: окна»") {
        `when` {
            runComposeUiTest {
                setContent { DemoApp(screens) }
                onNodeWithText(OPEN_WINDOWS_SAMPLE).performClick()
                waitForIdle()
                then {
                    onNodeWithText(WINDOWS_TITLE).assertExists()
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
