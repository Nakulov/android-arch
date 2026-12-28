package io.github.nakulov.strata.sample.dagger.payment

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmRoute

/** Первый экран кассы, когда заказ уже выбран: сразу подтверждение оплаты, без списка. */
fun createPaymentStartRoute(orderId: Long): Route {
    return ConfirmRoute(orderId = orderId, isOpenedFromList = false)
}
