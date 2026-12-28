package io.github.nakulov.strata.sample.dagger.orders.main.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface OrdersNavigation : NavigationNews {

    data class OpenPayment(
        val orderId: Long,
    ) : OrdersNavigation
}
