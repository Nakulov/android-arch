package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductAction
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductEffect
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
import io.github.nakulov.strata.screen.news.NoNavigation
import javax.inject.Inject

internal class ProductFeature
@Inject constructor(
    actor: ProductActor,
) : Feature<ProductAction, ProductState, ProductEffect, NoNavigation>(
    initialState = ProductState(),
    actor = actor,
    reducer = { state, effect ->
        when (effect) {
            is ProductEffect.Loaded -> state.copy(product = effect.product)
        }
    },
)
