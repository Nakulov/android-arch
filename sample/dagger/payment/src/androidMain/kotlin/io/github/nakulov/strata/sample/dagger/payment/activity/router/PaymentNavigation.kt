package io.github.nakulov.strata.sample.dagger.payment.activity.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface PaymentNavigation : NavigationNews {

    data object Closed : PaymentNavigation
}
