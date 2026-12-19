package io.github.nakulov.strata.sample.app.android.payment.main.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface PaymentActions : ViewActions {

    fun pay()

    fun cancel()
}
