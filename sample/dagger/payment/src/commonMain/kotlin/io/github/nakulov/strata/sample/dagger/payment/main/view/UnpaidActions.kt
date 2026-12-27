package io.github.nakulov.strata.sample.dagger.payment.main.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface UnpaidActions : ViewActions {

    fun openOrder(orderId: Long)
}
