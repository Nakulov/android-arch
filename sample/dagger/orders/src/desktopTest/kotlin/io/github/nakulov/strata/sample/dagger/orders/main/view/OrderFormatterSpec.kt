package io.github.nakulov.strata.sample.dagger.orders.main.view

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.kotest.core.spec.style.BehaviorSpec

class OrderFormatterSpec : BehaviorSpec({
    shouldReturnTest(expected = "Чайник, 2", options = TestOptions(name = "товар и количество через разделитель")) {
        OrderFormatter(separator = ", ").createLine(order = OrderModel(productName = "Чайник", quantity = 2))
    }
})
