package io.github.nakulov.strata.sample.app.android.session

sealed interface SessionNews {

    data object OpenHome : SessionNews, SessionNavigation

    data object OpenLogin : SessionNews, SessionNavigation

    data class OpenPayment(
        val orderId: Long,
    ) : SessionNews, SessionNavigation
}
