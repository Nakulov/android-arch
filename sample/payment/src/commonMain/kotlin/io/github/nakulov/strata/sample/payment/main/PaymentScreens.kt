package io.github.nakulov.strata.sample.payment.main

import androidx.compose.runtime.remember
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.payment.confirm.ConfirmScreen
import io.github.nakulov.strata.sample.payment.confirm.router.ConfirmRoute

// Экраны собственного стека PaymentActivity: приложение их не регистрирует.
internal fun createPaymentScreens(): Set<ScreenFactory<*>> {
    return setOf(
        screen<ConfirmRoute> { _ ->
            val confirmScreen = remember { ConfirmScreen() }
            confirmScreen.Content()
        },
    )
}
