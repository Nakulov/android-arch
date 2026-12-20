package io.github.nakulov.strata.sample.session.main.view

import io.github.nakulov.strata.screen.view.ViewActions

interface SessionActions : ViewActions {

    fun signIn()

    fun signOut()

    fun showError()

    fun dismissError()

    fun pay()

    fun applyPayment(paidOrderId: Long?)
}
