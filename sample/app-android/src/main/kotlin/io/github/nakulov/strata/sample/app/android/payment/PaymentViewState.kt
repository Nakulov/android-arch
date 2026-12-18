package io.github.nakulov.strata.sample.app.android.payment

import io.github.nakulov.strata.screen.view.ViewState

data class PaymentViewState(
    val orderId: Long,
) : ViewState
