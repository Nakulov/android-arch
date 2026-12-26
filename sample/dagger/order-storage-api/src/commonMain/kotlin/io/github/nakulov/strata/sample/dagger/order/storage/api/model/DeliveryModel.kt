package io.github.nakulov.strata.sample.dagger.order.storage.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Как покупатель получит заказ: заберёт сам или дождётся курьера. */
@Serializable
enum class DeliveryModel {

    @SerialName("PICKUP")
    PICKUP,

    @SerialName("COURIER")
    COURIER,
}
