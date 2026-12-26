package io.github.nakulov.strata.sample.dagger.checkout.api.model

/** Что оформляют: товар с номером [productId] в количестве [quantity]. */
data class CheckoutInput(
    val productId: Long,
    val quantity: Int,
)
