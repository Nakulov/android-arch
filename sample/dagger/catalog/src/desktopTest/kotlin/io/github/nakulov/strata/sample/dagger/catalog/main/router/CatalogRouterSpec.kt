package io.github.nakulov.strata.sample.dagger.catalog.main.router

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRoute
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk

class CatalogRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val ordersRoute = mockk<Route>()
    val orders = mockk<OrdersContract> {
        every { createRoute(Unit) } returns ordersRoute
    }
    val navigator = RecordingNavigator()
    val router = CatalogRouter(
        navigator = navigator,
        orders = orders,
        logger = mockk<StrataScreenLogger>(),
    )

    withGivens(
        nameFn = { case -> "новость: ${case.arg1}" },
        case(arg1 = CatalogNavigation.OpenProduct(id = 2), arg2 = ProductRoute(id = 2)),
        case(arg1 = CatalogNavigation.OpenOrders, arg2 = ordersRoute),
    ) { news, route ->
        `when` {
            router.onNavigation(news)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = route))
            }
        }
    }
})
