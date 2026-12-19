package io.github.nakulov.strata.sample.app.android.session.router

import io.github.nakulov.strata.screen.news.NavigationNews

sealed interface SessionNavigation : NavigationNews {

    data object OpenHome : SessionNavigation

    data object OpenLogin : SessionNavigation

    data class OpenPayment(
        val orderId: Long,
    ) : SessionNavigation
}
