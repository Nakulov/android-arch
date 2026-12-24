package io.github.nakulov.strata.sample.dagger.products.api

import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel

/** Товары магазина. Экраны видят только этот интерфейс, реализацию из `products` подставляет приложение. */
interface ProductStorage {

    fun getProducts(): List<ProductModel>

    /** Товара с таким [id] нет — ошибка в коде: номер приходит только из [getProducts]. */
    fun getProduct(id: Long): ProductModel
}
