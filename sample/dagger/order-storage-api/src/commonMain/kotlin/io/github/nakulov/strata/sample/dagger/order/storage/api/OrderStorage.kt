package io.github.nakulov.strata.sample.dagger.order.storage.api

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.NewOrderModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import kotlinx.coroutines.flow.Flow

/** Заказы магазина. Хранилище в приложении одно: заказ, добавленный одним экраном, открытая история видит сразу. */
interface OrderStorage {

    /** Заказы в том порядке, в котором их оформили: сначала нынешние, затем весь список после каждой перемены. */
    fun observeOrders(): Flow<List<OrderModel>>

    /** Сохраняет неоплаченный заказ и выдаёт ему номер: 1, 2, 3… */
    fun addOrder(order: NewOrderModel)

    /** Отмечает заказ с номером [orderId] оплаченным. Заказа с таким номером нет — ничего не меняется. */
    fun markPaid(orderId: Long)
}
