package io.github.nakulov.strata.sample.dagger.orders.main.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface OrdersActions : ViewActions {

    fun pay(orderId: Long)
}
