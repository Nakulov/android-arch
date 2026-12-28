package io.github.nakulov.strata.sample.dagger.payment.confirm.view.model

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.screen.view.ViewState

internal data class ConfirmViewState(
    val sessionId: Long,
    val isBackShown: Boolean,
    val order: OrderModel? = null,
) : ViewState
