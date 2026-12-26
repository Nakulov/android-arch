package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.strata.dagger.container.ContainerStacks
import io.github.nakulov.strata.navigation.Route
import javax.inject.Inject

// Стек один: шаги ложатся в него друг на друга, и «назад» ведёт по ним.
internal class CheckoutStacks
@Inject constructor() : ContainerStacks<CheckoutRoute> {

    override fun createStartRoutes(route: CheckoutRoute): List<Route> {
        return listOf(DeliveryRoute)
    }
}
