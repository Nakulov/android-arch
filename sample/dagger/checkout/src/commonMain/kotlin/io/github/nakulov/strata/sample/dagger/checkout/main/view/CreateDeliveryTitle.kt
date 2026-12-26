package io.github.nakulov.strata.sample.dagger.checkout.main.view

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel

private const val PICKUP = "Самовывоз"
private const val COURIER = "Курьер"

// Одна подпись на все шаги: что выбрали, то и увидят перед заказом.
internal fun createDeliveryTitle(delivery: DeliveryModel): String {
    return when (delivery) {
        DeliveryModel.PICKUP -> PICKUP
        DeliveryModel.COURIER -> COURIER
    }
}
