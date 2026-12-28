package io.github.nakulov.strata.sample.dagger.payment.activity.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.payment.api.PaymentOpener

// Оплата на Android — отдельная Activity поверх экрана, который её открыл.
internal class ActivityPaymentOpener : PaymentOpener {

    override fun open(navigator: Navigator, orderId: Long) {
        navigator.execute(NavigationCommand.Push(route = PaymentRoute(orderId = orderId)))
    }
}
