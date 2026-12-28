package io.github.nakulov.strata.sample.dagger.payment.shell

import android.content.Context
import android.content.Intent
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.dagger.payment.shell.router.PaymentRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.EqMatcher
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor

private const val ORDER_ID_KEY = "orderId"
private const val INTENT_ORDER_ID = 5L

class PaymentRouteEntrySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    given(name = "конструктор Intent подменён") {
        val context = mockk<Context>()
        val paymentIntent = mockk<Intent>()
        mockkConstructor(Intent::class) {
            every {
                constructedWith<Intent>(EqMatcher(context), EqMatcher(PaymentActivity::class.java))
                    .putExtra(ORDER_ID_KEY, INTENT_ORDER_ID)
            } returns paymentIntent
            shouldReturnTest(
                expected = paymentIntent,
                options = TestOptions(name = "Intent открывает PaymentActivity с номером заказа"),
            ) {
                paymentRouteEntry.intentFunction(context, PaymentRoute(orderId = INTENT_ORDER_ID))
            }
        }
    }
})
