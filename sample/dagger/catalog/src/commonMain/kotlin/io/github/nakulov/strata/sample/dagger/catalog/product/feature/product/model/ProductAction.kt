package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface ProductAction : Action {

    data object Load : ProductAction, Wish

    data object Increase : ProductAction, Wish

    data object Decrease : ProductAction, Wish

    data object Order : ProductAction, Wish

    data object ShowOrdered : ProductAction, Wish

    data object Close : ProductAction, Wish
}
