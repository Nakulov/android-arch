package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Internal
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel

internal sealed interface CheckoutAction : Action {

    data object Load : CheckoutAction, Wish

    data class SelectDelivery(
        val delivery: DeliveryModel,
    ) : CheckoutAction,
        Wish

    data object OpenReview : CheckoutAction, Wish

    data object ReturnToDelivery : CheckoutAction, Wish

    data object Order : CheckoutAction, Wish

    data object SaveOrder : CheckoutAction, Internal

    data object Close : CheckoutAction, Wish
}
