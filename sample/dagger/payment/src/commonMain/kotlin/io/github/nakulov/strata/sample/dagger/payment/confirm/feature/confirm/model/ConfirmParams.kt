package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model

// Что фиче нужно из маршрута: сам маршрут она не видит.
internal data class ConfirmParams(
    val orderId: Long,
)
