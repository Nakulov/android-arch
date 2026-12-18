package io.github.nakulov.strata.sample.app.android.payment

import io.github.nakulov.strata.screen.view.ViewActions

interface PaymentActions : ViewActions {

    fun pay()

    fun cancel()
}
