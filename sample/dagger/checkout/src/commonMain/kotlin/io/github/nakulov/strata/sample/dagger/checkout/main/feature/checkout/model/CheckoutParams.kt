package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model

// Что фиче нужно из маршрута: сам маршрут она не видит.
internal data class CheckoutParams(
    val productId: Long,
    val quantity: Int,
)
