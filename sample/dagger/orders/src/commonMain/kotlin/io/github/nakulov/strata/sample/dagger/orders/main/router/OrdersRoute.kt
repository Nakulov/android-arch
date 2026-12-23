package io.github.nakulov.strata.sample.dagger.orders.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("orders")
internal data object OrdersRoute : Route
