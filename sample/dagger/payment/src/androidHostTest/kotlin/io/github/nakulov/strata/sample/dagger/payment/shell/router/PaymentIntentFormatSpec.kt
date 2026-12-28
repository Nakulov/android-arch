package io.github.nakulov.strata.sample.dagger.payment.shell.router

import android.content.Intent
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

private const val ORDER_ID_KEY = "orderId"
private const val MISSING_ORDER_ID = 0L
private const val INTENT_ORDER_ID = 5L

class PaymentIntentFormatSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val intent = mockk<Intent>()
    // Отдельный объект: с самим intent тест прошёл бы и без вызова putExtra.
    val orderIntent = mockk<Intent>()

    shouldReturnTest(expected = orderIntent, options = TestOptions(name = "номер заказа записан")) {
        every { intent.putExtra(ORDER_ID_KEY, INTENT_ORDER_ID) } returns orderIntent
        PaymentIntentFormat.putOrderId(intent, INTENT_ORDER_ID)
    }

    shouldReturnTest(expected = INTENT_ORDER_ID, options = TestOptions(name = "номер заказа прочитан")) {
        every { intent.getLongExtra(ORDER_ID_KEY, MISSING_ORDER_ID) } returns INTENT_ORDER_ID
        PaymentIntentFormat.getOrderId(intent)
    }
})
