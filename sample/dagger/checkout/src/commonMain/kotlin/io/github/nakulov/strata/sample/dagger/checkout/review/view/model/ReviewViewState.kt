package io.github.nakulov.strata.sample.dagger.checkout.review.view.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.screen.view.ViewState

internal data class ReviewViewState(
    val delivery: DeliveryModel,
) : ViewState
