package io.github.nakulov.strata.sample.payment.main.view

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.payment.confirm.router.ConfirmRoute
import io.github.nakulov.strata.sample.payment.main.createPaymentScreens
import io.github.nakulov.strata.sample.payment.main.view.model.PaymentViewState
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.excludeRecords
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class PaymentViewSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val actions = mockk<PaymentActions>(relaxUnitFun = true)
    // Действия — параметр composable: Compose сравнивает их equals, это не вызов действия.
    excludeRecords { actions.equals(any()) }
    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        Screens(createPaymentScreens()),
        ConfirmRoute,
        logger,
    )
    val view = PaymentView(holder)

    given(name = "заказ показан, нажато «Оплатить»") {
        `when` {
            runComposeUiTest {
                setContent { view.Content(PaymentViewState(orderId = 7L), actions) }
                onNodeWithText(PAY_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(ORDER_TEXT).assertExists()
                    onNodeWithText(CONFIRM_TEXT).assertExists()
                    verifySequence { actions.pay() }
                }
            }
        }
    }

    given(name = "нажато «Отменить»") {
        `when` {
            runComposeUiTest {
                setContent { view.Content(PaymentViewState(orderId = 7L), actions) }
                onNodeWithText(CANCEL_TEXT).performClick()
                waitForIdle()
                then {
                    verifySequence { actions.cancel() }
                }
            }
        }
    }
})
