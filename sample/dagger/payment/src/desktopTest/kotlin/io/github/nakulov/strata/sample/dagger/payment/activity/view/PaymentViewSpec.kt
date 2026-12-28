package io.github.nakulov.strata.sample.dagger.payment.activity.view

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.sample.dagger.payment.activity.view.model.PaymentViewState
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.excludeRecords
import io.mockk.mockk
import io.mockk.verifySequence

@OptIn(ExperimentalTestApi::class)
class PaymentViewSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val actions = mockk<PaymentActions>(relaxUnitFun = true)
    // Действия — параметр composable: Compose сравнивает их equals, это не вызов действия.
    excludeRecords { actions.equals(any()) }
    val view = PaymentView(makeStackSlot())

    given(name = "касса заказа 5 показана, нажато «Закрыть»") {
        `when` {
            runComposeUiTest {
                setContent { view.Content(PaymentViewState(orderId = 5), actions) }
                onNodeWithText(CLOSE_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(ORDER_TEXT).assertExists()
                    onNodeWithText(STACK_TEXT).assertExists()
                    verifySequence { actions.close() }
                }
            }
        }
    }
})
