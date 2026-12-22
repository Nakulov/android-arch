package io.github.nakulov.strata.sample.app.android.navigation

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import io.github.nakulov.strata.sample.payment.PaymentContract
import io.github.nakulov.strata.sample.session.main.router.PaymentResult
import io.github.nakulov.strata.sample.session.main.router.PaymentRoute

// Оплата знает только номер заказа, сессия — свой маршрут и результат. Фича-модули друг от друга не зависят
// (STRATA-SCREEN-1), поэтому их сводит приложение.
internal class PaymentRouteContract : ActivityResultContract<PaymentRoute, PaymentResult>() {

    private val paymentContract = PaymentContract()

    override fun createIntent(context: Context, input: PaymentRoute): Intent {
        return paymentContract.createIntent(context, input.orderId)
    }

    override fun parseResult(resultCode: Int, intent: Intent?): PaymentResult {
        return PaymentResult(paidOrderId = paymentContract.parseResult(resultCode, intent))
    }
}
