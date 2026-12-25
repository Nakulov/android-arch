package io.github.nakulov.strata.sample.dagger.orders

import io.github.nakulov.strata.dagger.contract.ContractEntry
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersRoute

// В граф приложения контракт попадает сам, а получает его модуль, который открывает заказы.
@ContractEntry
internal fun createOrdersContract(): OrdersContract {
    return OrdersContract { _ -> OrdersRoute }
}
