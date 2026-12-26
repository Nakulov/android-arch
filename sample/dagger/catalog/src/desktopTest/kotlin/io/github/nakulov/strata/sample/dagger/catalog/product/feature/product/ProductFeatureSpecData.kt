package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

const val MUG_ID = 2L

fun makeMug(): ProductModel {
    return ProductModel(
        id = MUG_ID,
        name = "Кружка",
        description = "Держит чай тёплым",
    )
}
