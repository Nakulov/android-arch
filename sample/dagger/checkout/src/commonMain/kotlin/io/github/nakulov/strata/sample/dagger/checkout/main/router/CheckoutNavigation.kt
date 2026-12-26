package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface CheckoutNavigation : NavigationNews {

    data object OpenReview : CheckoutNavigation

    data object ReturnToDelivery : CheckoutNavigation

    data object Finished : CheckoutNavigation

    data object Closed : CheckoutNavigation
}
