package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.saving

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class CheckoutSaved(
    @SerialName("delivery")
    val delivery: DeliveryModel,
)
