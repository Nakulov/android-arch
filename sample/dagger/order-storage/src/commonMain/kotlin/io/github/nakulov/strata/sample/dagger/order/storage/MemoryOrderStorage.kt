package io.github.nakulov.strata.sample.dagger.order.storage

import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Пример без базы данных: заказы в памяти, после убийства процесса их нет. `@Singleton` — одно хранилище на всё
 * приложение: заказ, добавленный одним экраном, видят остальные.
 */
@Singleton
class MemoryOrderStorage
@Inject constructor() : OrderStorage {

    private val orders = MutableStateFlow<List<OrderModel>>(emptyList())

    override fun observeOrders(): Flow<List<OrderModel>> {
        return orders.asStateFlow()
    }

    override fun addOrder(order: OrderModel) {
        orders.update { saved -> saved + order }
    }
}
