package io.github.nakulov.strata.sample.dagger.payment.confirm.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface ConfirmNavigation : NavigationNews {

    data object Closed : ConfirmNavigation
}
