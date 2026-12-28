package io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.model

// Что Activity нужно из Intent: сам Intent ни фича, ни ViewModel не видят.
internal data class PaymentParams(
    val orderId: Long,
)
