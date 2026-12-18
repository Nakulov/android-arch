package io.github.nakulov.strata.sample.app.android.payment

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract

private const val ORDER_ID = "orderId"
private const val PAID_ORDER_ID = "paidOrderId"
private const val NO_ORDER = 0L

// Формат обмена с Activity оплаты — контракт приложения: вход — номер заказа, результат — номер оплаченного заказа,
// отмена и «назад» — null.
class PaymentContract : ActivityResultContract<Long, Long?>() {

    companion object {

        fun createPaidIntent(orderId: Long): Intent {
            return Intent().putExtra(PAID_ORDER_ID, orderId)
        }

        fun getOrderId(intent: Intent): Long {
            return intent.getLongExtra(ORDER_ID, NO_ORDER)
        }
    }

    override fun createIntent(context: Context, input: Long): Intent {
        return Intent(context, PaymentActivity::class.java).putExtra(ORDER_ID, input)
    }

    override fun parseResult(resultCode: Int, intent: Intent?): Long? {
        if (resultCode != Activity.RESULT_OK) return null
        return intent?.getLongExtra(PAID_ORDER_ID, NO_ORDER)
    }
}
