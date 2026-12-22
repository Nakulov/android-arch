package io.github.nakulov.strata.sample.session.main.router

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Ответ оплаты: номер оплаченного заказа; `null` — оплату отменили или вернулись «назад». */
@Serializable
@SerialName("payment_result")
data class PaymentResult(
    @SerialName("paid_order_id")
    val paidOrderId: Long?,
) : NavigationResult
