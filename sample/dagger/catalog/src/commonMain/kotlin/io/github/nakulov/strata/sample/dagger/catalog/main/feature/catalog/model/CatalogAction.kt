package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface CatalogAction : Action {

    data object Load : CatalogAction, Wish

    data class OpenProduct(
        val id: Long,
    ) : CatalogAction,
        Wish

    data object OpenOrders : CatalogAction, Wish
}
