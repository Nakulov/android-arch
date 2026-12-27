package io.github.nakulov.strata.sample.dagger.order.storage.api.model

/** Заказ, который ещё не сохранён: номер ему выдаст хранилище. */
data class NewOrderModel(
    val productName: String,
    val quantity: Int,
    val delivery: DeliveryModel,
)
