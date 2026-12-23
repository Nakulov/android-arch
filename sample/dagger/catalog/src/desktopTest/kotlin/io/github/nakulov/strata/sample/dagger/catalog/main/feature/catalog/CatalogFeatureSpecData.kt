package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

fun makeCatalogProducts(): List<ProductModel> {
    return listOf(
        ProductModel(
            id = 1,
            name = "Чайник",
            description = "Кипятит литр воды",
        ),
    )
}
