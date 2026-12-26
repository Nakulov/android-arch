package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("checkout")
internal data class CheckoutRoute(
    @SerialName("productId")
    val productId: Long,
    @SerialName("quantity")
    val quantity: Int,
) : ResultRoute<CheckoutResult>
