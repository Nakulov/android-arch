package io.github.nakulov.strata.sample.dagger.order.storage.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class DeliveryModel {
    @SerialName("PICKUP")
    PICKUP,

    @SerialName("COURIER")
    COURIER,
}
