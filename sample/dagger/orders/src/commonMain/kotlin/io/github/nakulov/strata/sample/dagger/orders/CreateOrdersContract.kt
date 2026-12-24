package io.github.nakulov.strata.sample.dagger.orders

import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersRoute

/** Контракт истории заказов: приложение кладёт его в граф, а получает его модуль, который открывает заказы. */
fun createOrdersContract(): OrdersContract {
    return OrdersContract { _ -> OrdersRoute }
}
