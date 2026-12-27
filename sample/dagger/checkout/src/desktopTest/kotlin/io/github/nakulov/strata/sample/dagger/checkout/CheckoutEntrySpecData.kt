package io.github.nakulov.strata.sample.dagger.checkout

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.NewOrderModel
import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

const val HOST_TEXT = "Экран под оформлением"
const val CHECKOUT_TITLE = "Чайник × 3"
const val PICKUP_TEXT = "Самовывоз"
const val COURIER_TEXT = "Курьер"
const val CLOSE_TEXT = "Отмена"
const val NEXT_TEXT = "Дальше"
const val REVIEW_COURIER_TEXT = "Доставка: Курьер"
const val BACK_TEXT = "Назад"
const val ORDER_TEXT = "Оформить"
const val KETTLE_ID = 1L
private const val KETTLE_NAME = "Чайник"

fun makeKettleOrder(): NewOrderModel {
    return NewOrderModel(
        productName = KETTLE_NAME,
        quantity = 3,
        delivery = DeliveryModel.COURIER,
    )
}

fun makeKettle(): ProductModel {
    return ProductModel(
        id = KETTLE_ID,
        name = KETTLE_NAME,
        description = "Кипятит литр воды",
    )
}
