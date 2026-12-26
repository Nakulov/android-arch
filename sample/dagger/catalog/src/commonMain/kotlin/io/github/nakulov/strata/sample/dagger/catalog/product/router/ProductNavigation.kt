package io.github.nakulov.strata.sample.dagger.catalog.product.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface ProductNavigation : NavigationNews {

    data class OpenCheckout(
        val productId: Long,
        val quantity: Int,
    ) : ProductNavigation

    data object Closed : ProductNavigation
}
