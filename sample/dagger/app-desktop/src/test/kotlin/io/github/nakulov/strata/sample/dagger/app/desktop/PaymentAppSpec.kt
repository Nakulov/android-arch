package io.github.nakulov.strata.sample.dagger.app.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.sample.dagger.app.desktop.fixture.TestWindows
import io.github.nakulov.strata.sample.dagger.app.desktop.fixture.createWindowOwner
import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec

// Граф настоящий: два стека приложения, общее хранилище заказов и сеанс у каждой кассы.
@OptIn(ExperimentalTestApi::class)
class PaymentAppSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val component = DaggerAppComponent.create()
    val firstPayment = createWindowOwner()
    val shopAction: @Composable () -> Unit = { ShopApp(component) }
    val paymentAction: @Composable () -> Unit = { PaymentApp(component, UnpaidRoute) }
    val windows = mutableStateMapOf(createWindowOwner() to shopAction, firstPayment to paymentAction)

    given(name = "заказ из окна магазина оплачен в кассе") {
        `when` {
            runComposeUiTest {
                setContent { TestWindows(windows) }
                orderKettle()
                onNodeWithText(UNPAID_KETTLE_TEXT).performClick()
                waitForIdle()
                onNodeWithText(PAY_TEXT).performClick()
                waitForIdle()
                onSection(ORDERS_TITLE).performClick()
                waitForIdle()
                then {
                    onNodeWithText(PAID_TEXT).assertExists()
                    onNodeWithText(PAID_KETTLE_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "открыты две кассы, первая закрыта") {
        `when` {
            runComposeUiTest {
                setContent { TestWindows(windows) }
                orderKettle()
                onNodeWithText(FIRST_SESSION_TEXT).assertExists()
                runOnIdle { windows[createWindowOwner()] = paymentAction }
                onNodeWithText(SECOND_SESSION_TEXT).assertExists()
                runOnIdle { windows -= firstPayment }
                runOnIdle {
                    firstPayment.viewModelStore
                        .clear()
                }
                onNodeWithText(UNPAID_KETTLE_TEXT).performClick()
                waitForIdle()
                onNodeWithText(PAY_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(FIRST_SESSION_TEXT).assertDoesNotExist()
                    onNodeWithText(SECOND_SESSION_TEXT).assertExists()
                    onNodeWithText(PAID_TEXT).assertExists()
                }
            }
        }
    }
})
