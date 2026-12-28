package io.github.nakulov.strata.sample.dagger.payment.activity.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Маршрут самой PaymentActivity: лежит в стеке того, кто её открыл.
@Serializable
@SerialName("payment")
internal data class PaymentRoute(
    @SerialName("orderId")
    val orderId: Long,
) : Route
