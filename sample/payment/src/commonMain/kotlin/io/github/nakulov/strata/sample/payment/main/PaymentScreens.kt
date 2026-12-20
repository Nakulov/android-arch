package io.github.nakulov.strata.sample.payment.main

import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.payment.confirm.PaymentConfirm
import io.github.nakulov.strata.sample.payment.confirm.router.ConfirmRoute

// Экраны собственного стека PaymentActivity: приложение их не регистрирует.
internal fun createPaymentScreens(): Set<ScreenFactory<*>> {
    return setOf(screen<ConfirmRoute> { _ -> PaymentConfirm() })
}
