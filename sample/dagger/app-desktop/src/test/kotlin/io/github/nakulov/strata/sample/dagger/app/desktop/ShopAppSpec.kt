package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec

// Граф настоящий: проверяется, что приложение собрало экраны, хранилища и контракты вместе.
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
                    onNodeWithText(KETTLE_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "карточка открыта, затем «Заказы» и снова «Каталог»") {
        `when` {
            runComposeUiTest {
                setContent { ShopApp(component) }
                onNodeWithText(KETTLE_TEXT).performClick()
                waitForIdle()
                onSection(ORDERS_TITLE).performClick()
                waitForIdle()
                onNodeWithText(NO_ORDERS_TEXT).assertExists()
                onSection(CATALOG_TITLE).performClick()
                waitForIdle()
                then {
                    onNodeWithText(ORDER_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "«Заказы» уже открывали, затем оформлены три чайника с курьером") {
        `when` {
            runComposeUiTest {
                setContent { ShopApp(component) }
                onSection(ORDERS_TITLE).performClick()
                waitForIdle()
                onSection(CATALOG_TITLE).performClick()
                waitForIdle()
                onNodeWithText(KETTLE_TEXT).performClick()
                waitForIdle()
                onNodeWithText(INCREASE_TEXT).performClick()
                onNodeWithText(INCREASE_TEXT).performClick()
                onNodeWithText(ORDER_TEXT).performClick()
                waitForIdle()
                onNodeWithText(COURIER_TEXT).performClick()
                onNodeWithText(NEXT_TEXT).performClick()
                waitForIdle()
                onNodeWithText(FINISH_TEXT).performClick()
                waitForIdle()
                onNodeWithText(ORDERED_TEXT).assertExists()
                onSection(ORDERS_TITLE).performClick()
                waitForIdle()
                then {
                    onNodeWithText(THREE_KETTLES_TEXT).assertExists()
                }
            }
        }
    }
})
