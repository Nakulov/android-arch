package io.github.nakulov.strata.sample.dagger.payment.api

import io.github.nakulov.strata.navigation.holder.Navigator

/**
 * Открывает оплату заказа. Чем она открывается, решает приложение: на Android это отдельная Activity, на desktop —
 * окно кассы.
 */
fun interface PaymentOpener {

    /**
     * Открывает оплату заказа [orderId]. Команда навигации, если она нужна, идёт в [navigator] открывшего экрана.
     */
    fun open(navigator: Navigator, orderId: Long)
}
