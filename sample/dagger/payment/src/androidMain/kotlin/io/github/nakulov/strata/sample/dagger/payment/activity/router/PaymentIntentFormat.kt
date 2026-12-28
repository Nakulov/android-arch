package io.github.nakulov.strata.sample.dagger.payment.activity.router

import android.content.Intent

private const val ORDER_ID = "orderId"
private const val NO_ORDER = 0L

// С чем открывают PaymentActivity: номер заказа.
internal object PaymentIntentFormat {

    fun putOrderId(intent: Intent, orderId: Long): Intent {
        return intent.putExtra(ORDER_ID, orderId)
    }

    fun getOrderId(intent: Intent): Long {
        return intent.getLongExtra(ORDER_ID, NO_ORDER)
    }
}
