package io.github.nakulov.strata.sample.dagger.app.desktop

import io.github.nakulov.strata.sample.dagger.app.desktop.window.WindowContent
import io.github.nakulov.strata.sample.dagger.payment.createPaymentStartRoute

const val UNPAID_KETTLE_TEXT = "Чайник × 1"
const val PAID_KETTLE_TEXT = "Чайник × 1, самовывоз, оплачен"
const val PAY_TEXT = "Оплатить"
const val PAID_TEXT = "Оплачено"
const val FIRST_SESSION_TEXT = "Сеанс 1"
const val SECOND_SESSION_TEXT = "Сеанс 2"
const val KETTLE_ORDER_ID = 1L

internal fun makeOpenedPayment(): Map<Int, WindowContent> {
    return mapOf(
        0 to WindowContent.Shop,
        1 to WindowContent.Payment(startRoute = createPaymentStartRoute(KETTLE_ORDER_ID)),
    )
}
