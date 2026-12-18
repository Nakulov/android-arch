package io.github.nakulov.strata.sample.app.android.session

interface SessionActions {

    fun signIn()

    fun signOut()

    fun showError()

    fun dismissError()

    fun pay()

    fun applyPayment(paidOrderId: Long?)
}
