package io.github.nakulov.strata.sample.dagger.orders

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.screenEntry
import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersRoute
import io.github.nakulov.strata.sample.dagger.orders.main.view.OrdersView
import io.github.nakulov.strata.sample.dagger.orders.main.viewmodel.OrdersViewModel

@ScreenEntry
internal val ordersEntry = screenEntry<OrdersRoute, OrdersView, OrdersViewModel>()
