package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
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
    preProcessor = createReactions {
        on<CatalogEffect.ProductOpened> { opened, _ -> out(CatalogNavigation.OpenProduct(id = opened.id)) }
        on<CatalogEffect.OrdersOpened> { _, _ -> out(CatalogNavigation.OpenOrders) }
    },
)
