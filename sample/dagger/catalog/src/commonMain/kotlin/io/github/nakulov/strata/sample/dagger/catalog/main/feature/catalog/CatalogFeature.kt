package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogAction
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogEffect
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogState
import io.github.nakulov.strata.screen.news.NoNavigation
import javax.inject.Inject

internal class CatalogFeature
@Inject constructor(
    actor: CatalogActor,
) : Feature<CatalogAction, CatalogState, CatalogEffect, NoNavigation>(
    initialState = CatalogState(products = emptyList()),
    actor = actor,
    reducer = { state, effect ->
        when (effect) {
            is CatalogEffect.Loaded -> state.copy(products = effect.products)
        }
    },
)
