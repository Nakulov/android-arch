package io.github.nakulov.strata.sample.dagger.payment.main.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface UnpaidNavigation : NavigationNews {

    data class OpenConfirm(
        val orderId: Long,
    ) : UnpaidNavigation
}
