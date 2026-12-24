package io.github.nakulov.strata.sample.dagger.catalog.product.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface ProductNavigation : NavigationNews {

    data object Closed : ProductNavigation
}
