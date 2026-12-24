package io.github.nakulov.strata.sample.dagger.catalog.main.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface CatalogNavigation : NavigationNews {

    data class OpenProduct(
        val id: Long,
    ) : CatalogNavigation

    data object OpenOrders : CatalogNavigation
}
