package io.github.nakulov.strata.sample.dagger.orders

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersRoute
import io.github.nakulov.strata.sample.dagger.orders.main.view.OrderFormatterModule
import io.github.nakulov.strata.sample.dagger.orders.main.view.OrdersView
import io.github.nakulov.strata.sample.dagger.orders.main.viewmodel.OrdersViewModel

@ScreenEntry(modules = [OrderFormatterModule::class])
internal val ordersEntry = createScreenEntry<OrdersRoute, OrdersView, OrdersViewModel>()
