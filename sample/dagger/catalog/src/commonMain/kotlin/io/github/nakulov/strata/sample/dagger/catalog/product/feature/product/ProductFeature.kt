package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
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
            is ProductEffect.Ordered -> state
            is ProductEffect.Closed -> state
        }
    },
    preProcessor = { _, effect ->
        when (effect) {
            is ProductEffect.Closed -> listOf(Reaction.Out(news = ProductNavigation.Closed))
            else -> emptyList()
        }
    },
    postProcessor = { _, effect ->
        when (effect) {
            is ProductEffect.Ordered -> listOf(Reaction.Out(news = ProductEvent.Ordered))
            else -> emptyList()
        }
    },
    saver = ProductSaver(),
)

private fun createDecreasedState(state: ProductState): ProductState {
    if (!state.canDecrease) return state
    return state.copy(quantity = state.quantity - 1)
}
