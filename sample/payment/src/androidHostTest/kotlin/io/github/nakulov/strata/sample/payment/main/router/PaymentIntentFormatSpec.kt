package io.github.nakulov.strata.sample.payment.main.router

import android.content.Intent
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class PaymentIntentFormatSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val intent = mockk<Intent>()

    shouldReturnTest(expected = intent, options = TestOptions(name = "номер заказа записан")) {
        every { intent.putExtra(ORDER_ID_KEY, INTENT_ORDER_ID) } returns intent
        PaymentIntentFormat.putOrderId(intent, INTENT_ORDER_ID)
    }

    shouldReturnTest(expected = INTENT_ORDER_ID, options = TestOptions(name = "номер заказа прочитан")) {
        every { intent.getLongExtra(ORDER_ID_KEY, MISSING_ORDER_ID) } returns INTENT_ORDER_ID
        PaymentIntentFormat.getOrderId(intent)
    }

    shouldReturnTest(expected = INTENT_ORDER_ID, options = TestOptions(name = "номер оплаченного заказа прочитан")) {
        every { intent.getLongExtra(PAID_ORDER_ID_KEY, MISSING_ORDER_ID) } returns INTENT_ORDER_ID
        PaymentIntentFormat.getPaidOrderId(intent)
    }
})
