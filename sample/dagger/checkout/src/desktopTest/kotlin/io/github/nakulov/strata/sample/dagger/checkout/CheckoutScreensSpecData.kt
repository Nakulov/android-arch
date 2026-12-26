package io.github.nakulov.strata.sample.dagger.checkout

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

const val HOST_TEXT = "Экран под оформлением"
const val CHECKOUT_TITLE = "Чайник × 3"
const val PICKUP_TEXT = "Самовывоз"
const val COURIER_TEXT = "Курьер"
const val CLOSE_TEXT = "Отмена"
const val KETTLE_ID = 1L

fun makeKettle(): ProductModel {
    return ProductModel(
        id = KETTLE_ID,
        name = "Чайник",
        description = "Кипятит литр воды",
    )
}
