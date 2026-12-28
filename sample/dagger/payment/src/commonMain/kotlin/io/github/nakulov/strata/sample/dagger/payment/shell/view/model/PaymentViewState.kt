package io.github.nakulov.strata.sample.dagger.payment.shell.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class PaymentViewState(
    val orderId: Long,
) : ViewState
