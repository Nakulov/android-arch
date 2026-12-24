package io.github.nakulov.strata.sample.dagger.orders

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.contract.createRoute
import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersRoute
import io.kotest.core.spec.style.BehaviorSpec

class CreateOrdersContractSpec : BehaviorSpec({
    shouldReturnTest(expected = OrdersRoute, options = TestOptions(name = "контракт ведёт на историю заказов")) {
        createOrdersContract().createRoute()
    }
})
