package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.NewOrderModel
import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

const val KETTLE_ID = 1L
private const val KETTLE_NAME = "Чайник"

fun makeKettle(): ProductModel {
    return ProductModel(
        id = KETTLE_ID,
        name = KETTLE_NAME,
        description = "Кипятит литр воды",
    )
}

fun makeCourierOrder(): NewOrderModel {
    return NewOrderModel(
        productName = KETTLE_NAME,
        quantity = 3,
        delivery = DeliveryModel.COURIER,
    )
}
