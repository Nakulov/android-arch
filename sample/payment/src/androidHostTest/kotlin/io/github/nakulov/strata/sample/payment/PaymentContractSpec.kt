package io.github.nakulov.strata.sample.payment

import android.app.Activity
import android.content.Context
import android.content.Intent
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.payment.main.router.INTENT_ORDER_ID
import io.github.nakulov.strata.sample.payment.main.router.MISSING_ORDER_ID
import io.github.nakulov.strata.sample.payment.main.router.ORDER_ID_KEY
import io.github.nakulov.strata.sample.payment.main.router.PAID_ORDER_ID_KEY
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor

class PaymentContractSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val paidIntent = mockk<Intent>()
    val contract = PaymentContract()

    given(name = "конструктор Intent подменён") {
        mockkConstructor(Intent::class) {
            every { anyConstructed<Intent>().putExtra(ORDER_ID_KEY, INTENT_ORDER_ID) } returns paidIntent
            shouldReturnTest(expected = paidIntent, options = TestOptions(name = "вход оплаты")) {
                contract.createIntent(mockk<Context>(), INTENT_ORDER_ID)
            }
        }
    }

    shouldReturnTest(expected = INTENT_ORDER_ID, options = TestOptions(name = "заказ оплачен")) {
        every { paidIntent.getLongExtra(PAID_ORDER_ID_KEY, MISSING_ORDER_ID) } returns INTENT_ORDER_ID
        contract.parseResult(Activity.RESULT_OK, paidIntent)
    }

    shouldReturnTest(expected = null, options = TestOptions(name = "оплата отменена")) {
        contract.parseResult(Activity.RESULT_CANCELED, intent = null)
    }

    shouldReturnTest(expected = null, options = TestOptions(name = "успех без данных")) {
        contract.parseResult(Activity.RESULT_OK, intent = null)
    }
})
