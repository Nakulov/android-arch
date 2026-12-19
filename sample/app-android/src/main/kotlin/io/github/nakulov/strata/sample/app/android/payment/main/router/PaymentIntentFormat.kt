package io.github.nakulov.strata.sample.app.android.payment.main.router

import android.content.Intent

private const val ORDER_ID = "orderId"
private const val PAID_ORDER_ID = "paidOrderId"
private const val NO_ORDER = 0L

// Формат обмена с Activity оплаты: вход — номер заказа, результат — номер оплаченного заказа.
internal object PaymentIntentFormat {

    fun putOrderId(intent: Intent, orderId: Long): Intent {
        return intent.putExtra(ORDER_ID, orderId)
    }

    fun getOrderId(intent: Intent): Long {
        return intent.getLongExtra(ORDER_ID, NO_ORDER)
    }

    fun createPaidIntent(orderId: Long): Intent {
        return Intent().putExtra(PAID_ORDER_ID, orderId)
    }

    fun getPaidOrderId(intent: Intent): Long {
        return intent.getLongExtra(PAID_ORDER_ID, NO_ORDER)
    }
}
