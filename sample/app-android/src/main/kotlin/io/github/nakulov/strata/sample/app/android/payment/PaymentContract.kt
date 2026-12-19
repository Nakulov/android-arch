package io.github.nakulov.strata.sample.app.android.payment

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import io.github.nakulov.strata.sample.app.android.payment.main.PaymentActivity
import io.github.nakulov.strata.sample.app.android.payment.main.router.PaymentIntentFormat

/**
 * Открытие оплаты: вход — номер заказа, результат — номер оплаченного заказа, отмена и «назад» — `null`.
 */
class PaymentContract : ActivityResultContract<Long, Long?>() {

    override fun createIntent(context: Context, input: Long): Intent {
        return PaymentIntentFormat.putOrderId(Intent(context, PaymentActivity::class.java), input)
    }

    override fun parseResult(resultCode: Int, intent: Intent?): Long? {
        if (resultCode != Activity.RESULT_OK) return null
        return intent?.let { paidIntent -> PaymentIntentFormat.getPaidOrderId(paidIntent) }
    }
}
