package io.github.nakulov.strata.sample.dagger.payment.confirm.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface ConfirmActions : ViewActions {

    fun pay()

    fun close()
}
