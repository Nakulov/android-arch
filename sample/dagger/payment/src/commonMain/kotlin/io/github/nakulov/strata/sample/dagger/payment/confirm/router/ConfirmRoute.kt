package io.github.nakulov.strata.sample.dagger.payment.confirm.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("confirm")
internal data class ConfirmRoute(
    @SerialName("orderId")
    val orderId: Long,
) : Route
