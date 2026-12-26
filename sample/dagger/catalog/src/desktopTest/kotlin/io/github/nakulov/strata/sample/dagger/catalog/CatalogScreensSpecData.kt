package io.github.nakulov.strata.sample.dagger.catalog

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

const val BACK_TEXT = "Назад"
const val DECREASE_TEXT = "−"
const val INCREASE_TEXT = "+"
const val ORDER_TEXT = "Заказать"
const val ORDERED_TEXT = "Заказ оформлен"
private const val KETTLE_ID = 1L
const val KETTLE_NAME = "Чайник"
private const val KETTLE_DESCRIPTION = "Кипятит литр воды"
const val MUG_ID = 2L
const val MUG_NAME = "Кружка"
const val MUG_DESCRIPTION = "Держит чай тёплым"

fun makeProducts(): List<ProductModel> {
    return listOf(makeKettle(), makeMug())
}

private fun makeKettle(): ProductModel {
    return ProductModel(
        id = KETTLE_ID,
        name = KETTLE_NAME,
        description = KETTLE_DESCRIPTION,
    )
}

fun makeMug(): ProductModel {
    return ProductModel(
        id = MUG_ID,
        name = MUG_NAME,
        description = MUG_DESCRIPTION,
    )
}

fun makeMugOrder(): OrderModel {
    return OrderModel(
        productName = MUG_NAME,
        quantity = 1,
        delivery = DeliveryModel.PICKUP,
    )
}
