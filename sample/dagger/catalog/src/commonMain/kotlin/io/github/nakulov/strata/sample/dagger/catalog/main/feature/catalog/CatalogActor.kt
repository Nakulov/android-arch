package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogAction
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogEffect
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogState
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

internal class CatalogActor
@Inject constructor(
    private val storage: ProductStorage,
) : Actor<CatalogAction, CatalogState, CatalogEffect>() {

    init {
        // Данные в памяти: ошибка здесь — ошибка в коде, приложение падает.
        on<CatalogAction.Load>(Strategy.Latest, errorFunction = { _ -> null }) { _, _ ->
            flowOf(CatalogEffect.Loaded(products = storage.getProducts()))
        }
        on<CatalogAction.OpenProduct>(Strategy.Sequential, errorFunction = { _ -> null }) { action, _ ->
            flowOf(CatalogEffect.ProductOpened(id = action.id))
        }
        on<CatalogAction.OpenOrders>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            flowOf(CatalogEffect.OrdersOpened)
        }
    }
}
