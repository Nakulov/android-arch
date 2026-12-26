package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductAction
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductEffect
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.saving.ProductSaver
import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductNavigation
import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductEvent
import io.github.nakulov.strata.screen.news.ScreenNews
import javax.inject.Inject

internal class ProductFeature
@Inject constructor(
    actor: ProductActor,
) : Feature<ProductAction, ProductState, ProductEffect, ScreenNews>(
    initialState = ProductState(),
    actor = actor,
    reducer = { state, effect ->
        when (effect) {
            is ProductEffect.Loaded -> state.copy(product = effect.product)
            is ProductEffect.Increased -> state.copy(quantity = state.quantity + 1)
            is ProductEffect.Decreased -> createDecreasedState(state)
            is ProductEffect.CheckoutRequested -> state
            is ProductEffect.Ordered -> state
            is ProductEffect.Closed -> state
        }
    },
    preProcessor = createReactions {
        on<ProductEffect.CheckoutRequested> { effect, _ ->
            out(ProductNavigation.OpenCheckout(productId = effect.productId, quantity = effect.quantity))
        }
        on<ProductEffect.Closed> { _, _ -> out(ProductNavigation.Closed) }
    },
    postProcessor = createReactions {
        on<ProductEffect.Ordered> { _, _ -> out(ProductEvent.Ordered) }
    },
    saver = ProductSaver(),
)

private fun createDecreasedState(state: ProductState): ProductState {
    if (!state.canDecrease) return state
    return state.copy(quantity = state.quantity - 1)
}
