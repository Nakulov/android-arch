package io.github.nakulov.strata.sample.dagger.catalog.product.view.model

import io.github.nakulov.strata.screen.news.ViewNews

internal sealed interface ProductEvent : ViewNews {

    data object Ordered : ProductEvent
}
