package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogAction
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogEffect
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogState
import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogNavigation
import javax.inject.Inject

internal class CatalogFeature
@Inject constructor(
    actor: CatalogActor,
) : Feature<CatalogAction, CatalogState, CatalogEffect, CatalogNavigation>(
    initialState = CatalogState(products = emptyList()),
    actor = actor,
    reducer = { state, effect ->
        when (effect) {
            is CatalogEffect.Loaded -> state.copy(products = effect.products)
            is CatalogEffect.ProductOpened -> state
            is CatalogEffect.OrdersOpened -> state
        }
    },
    preProcessor = { _, effect ->
        when (effect) {
            is CatalogEffect.Loaded -> emptyList()
            is CatalogEffect.ProductOpened -> listOf(Reaction.Out(news = CatalogNavigation.OpenProduct(id = effect.id)))
            is CatalogEffect.OrdersOpened -> listOf(Reaction.Out(news = CatalogNavigation.OpenOrders))
        }
    },
)
