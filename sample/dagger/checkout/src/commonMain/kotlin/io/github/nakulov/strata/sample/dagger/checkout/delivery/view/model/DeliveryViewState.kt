package io.github.nakulov.strata.sample.dagger.checkout.delivery.view.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.screen.view.ViewState

internal data class DeliveryViewState(
    val selected: DeliveryModel,
) : ViewState
