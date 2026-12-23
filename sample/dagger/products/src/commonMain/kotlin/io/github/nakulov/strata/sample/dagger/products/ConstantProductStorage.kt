package io.github.nakulov.strata.sample.dagger.products

import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel
import javax.inject.Inject

/** Пример без сети: товары — постоянный список. */
class ConstantProductStorage
@Inject constructor() : ProductStorage {

    private val products = listOf(
        ProductModel(
            id = 1,
            name = "Чайник",
            description = "Кипятит литр воды за три минуты",
        ),
        ProductModel(
            id = 2,
            name = "Кружка",
            description = "Держит чай тёплым целый час",
        ),
        ProductModel(
            id = 3,
            name = "Ложка",
            description = "Размешивает сахар без звона",
        ),
    )

    override fun getProducts(): List<ProductModel> {
        return products
    }

    override fun getProduct(id: Long): ProductModel {
        return checkNotNull(products.find { product -> product.id == id }) { "Нет товара с id $id" }
    }
}
