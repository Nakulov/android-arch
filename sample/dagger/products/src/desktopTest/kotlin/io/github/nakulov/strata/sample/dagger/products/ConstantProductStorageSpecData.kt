package io.github.nakulov.strata.sample.dagger.products

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

const val KETTLE_ID = 1L
const val SPOON_ID = 3L

fun makeProducts(): List<ProductModel> {
    return listOf(
        makeKettle(),
        makeMug(),
        makeSpoon(),
    )
}

fun makeKettle(): ProductModel {
    return ProductModel(
        id = KETTLE_ID,
        name = "Чайник",
        description = "Кипятит литр воды за три минуты",
    )
}

fun makeSpoon(): ProductModel {
    return ProductModel(
        id = SPOON_ID,
        name = "Ложка",
        description = "Размешивает сахар без звона",
    )
}

private fun makeMug(): ProductModel {
    return ProductModel(
        id = 2,
        name = "Кружка",
        description = "Держит чай тёплым целый час",
    )
}
