package io.github.nakulov.strata.sample.dagger.orders.api

import io.github.nakulov.strata.navigation.contract.ScreenContract

/** Открытие истории заказов из другого модуля: сам маршрут — `internal` в `sample:dagger:orders`. */
fun interface OrdersContract : ScreenContract<Unit>
