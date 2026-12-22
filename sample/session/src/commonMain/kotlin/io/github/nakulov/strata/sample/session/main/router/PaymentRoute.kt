package io.github.nakulov.strata.sample.session.main.router

import io.github.nakulov.strata.navigation.ResultRoute
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут оплаты заказа: открывает Activity оплаты, её ответ получает Router сессии. */
@Serializable
@SerialName("payment")
data class PaymentRoute(
    @SerialName("order_id")
    val orderId: Long,
) : ResultRoute<PaymentResult>
