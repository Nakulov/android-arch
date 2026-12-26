package io.github.nakulov.strata.sample.dagger.order.storage.api.model

data class OrderModel(
    val productName: String,
    val quantity: Int,
    val delivery: DeliveryModel,
)
