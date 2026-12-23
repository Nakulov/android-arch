package io.github.nakulov.strata.sample.dagger.order.storage.api

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel

/** Заказы магазина. В приложении хранилище одно: карточка товара пишет в него, а история заказов читает. */
interface OrderStorage {

    /** Заказы в том порядке, в котором их оформили. */
    fun getOrders(): List<OrderModel>

    fun addOrder(order: OrderModel)
}
