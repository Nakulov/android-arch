package io.github.nakulov.strata.sample.dagger.payment

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmRoute
import io.kotest.core.spec.style.BehaviorSpec

class CreatePaymentStartRouteSpec : BehaviorSpec({
    shouldReturnTest(
        expected = ConfirmRoute(orderId = 5, isOpenedFromList = false),
        options = TestOptions(name = "касса начинается с подтверждения заказа"),
    ) {
        createPaymentStartRoute(orderId = 5)
    }
})
