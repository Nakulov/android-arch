package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model

// Что экрану нужно из маршрута: сам маршрут ни фича, ни ViewModel не видят.
internal data class ConfirmParams(
    val orderId: Long,
    val isOpenedFromList: Boolean,
)
