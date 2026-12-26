package io.github.nakulov.strata.sample.dagger.checkout.main.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class CheckoutViewState(
    val quantity: Int,
    val productName: String? = null,
) : ViewState
