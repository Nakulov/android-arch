package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

const val MUG_ID = 2L
private const val MUG_NAME = "Кружка"

fun makeMug(): ProductModel {
    return ProductModel(
        id = MUG_ID,
        name = MUG_NAME,
        description = "Держит чай тёплым",
    )
}

fun makeMugOrder(): OrderModel {
    return OrderModel(
        productName = MUG_NAME,
        quantity = 2,
        delivery = DeliveryModel.PICKUP,
    )
}
