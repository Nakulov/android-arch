package io.github.nakulov.strata.sample.dagger.order.storage

import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Пример без базы данных: заказы в памяти, после убийства процесса их нет. `@Singleton` — одно хранилище на всё
 * приложение. Экраны обращаются к нему только из главного потока.
 */
@Singleton
class MemoryOrderStorage
@Inject constructor() : OrderStorage {

    private val orders = mutableListOf<OrderModel>()

    override fun getOrders(): List<OrderModel> {
        return orders.toList()
    }

    override fun addOrder(order: OrderModel) {
        orders.add(order)
    }
}
