package io.github.nakulov.strata.sample.session.main.router

// Открытие Activity оплаты: Router просит, Activity реализует лаунчером Activity Result API — навигация Activity
// не знает.
fun interface PaymentLauncher {

    fun open(orderId: Long)
}
