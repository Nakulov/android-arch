package io.github.nakulov.strata.sample.app.android.session.view

import io.github.nakulov.strata.screen.view.ViewActions

interface SessionActions : ViewActions {

    fun signIn()

    fun signOut()

    fun showError()

    fun dismissError()

    fun pay()

    fun applyPayment(paidOrderId: Long?)
}
