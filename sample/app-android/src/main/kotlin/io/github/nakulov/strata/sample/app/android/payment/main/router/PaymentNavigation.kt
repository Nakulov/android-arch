package io.github.nakulov.strata.sample.app.android.payment.main.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface PaymentNavigation : NavigationNews {

    data class Paid(
        val orderId: Long,
    ) : PaymentNavigation

    data object Cancelled : PaymentNavigation
}
