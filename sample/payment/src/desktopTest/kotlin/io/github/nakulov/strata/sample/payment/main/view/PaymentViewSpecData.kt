package io.github.nakulov.strata.sample.payment.main.view

import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.payment.confirm.PaymentConfirm
import io.github.nakulov.strata.sample.payment.confirm.router.PaymentRoute

const val ORDER_TEXT = "Заказ №7"
const val PAY_TEXT = "Оплатить"
const val CANCEL_TEXT = "Отменить"
const val CONFIRM_TEXT = "Подтвердите оплату на панели сверху"

fun makeConfirmScreens(): Screens {
    return Screens(setOf(screen<PaymentRoute> { _ -> PaymentConfirm() }))
}
