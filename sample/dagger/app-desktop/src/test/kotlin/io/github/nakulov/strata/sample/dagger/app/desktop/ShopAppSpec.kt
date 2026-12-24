package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec

// Граф настоящий: проверяется, что приложение собрало экраны, хранилища и контракт вместе.
@OptIn(ExperimentalTestApi::class)
class ShopAppSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val component = DaggerAppComponent.create()

    given(name = "карточка открыта и закрыта") {
        `when` {
            runComposeUiTest {
                setContent { ShopApp(component) }
                onNodeWithText(KETTLE_TEXT).performClick()
                waitForIdle()
                onNodeWithText(ORDER_TEXT).assertExists()
                onNodeWithText(BACK_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(ORDER_TEXT).assertDoesNotExist()
                    onNodeWithText(CATALOG_TITLE).assertExists()
                }
            }
        }
    }

    given(name = "«Заказы» открыты до первого заказа") {
        `when` {
            runComposeUiTest {
                setContent { ShopApp(component) }
                onNodeWithText(ORDERS_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(NO_ORDERS_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "заказаны три чайника") {
        `when` {
            runComposeUiTest {
                setContent { ShopApp(component) }
                onNodeWithText(KETTLE_TEXT).performClick()
                waitForIdle()
                onNodeWithText(INCREASE_TEXT).performClick()
                onNodeWithText(INCREASE_TEXT).performClick()
                onNodeWithText(ORDER_TEXT).performClick()
                onNodeWithText(BACK_TEXT).performClick()
                waitForIdle()
                onNodeWithText(ORDERS_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(THREE_KETTLES_TEXT).assertExists()
                }
            }
        }
    }
})
