package io.github.nakulov.strata.sample.dagger.order.storage.api

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import kotlinx.coroutines.flow.Flow

/** Заказы магазина. Хранилище в приложении одно: заказ, добавленный одним экраном, открытая история видит сразу. */
interface OrderStorage {

    /** Заказы в том порядке, в котором их оформили: сначала нынешние, затем весь список после каждого нового. */
    fun observeOrders(): Flow<List<OrderModel>>

    fun addOrder(order: OrderModel)
}
