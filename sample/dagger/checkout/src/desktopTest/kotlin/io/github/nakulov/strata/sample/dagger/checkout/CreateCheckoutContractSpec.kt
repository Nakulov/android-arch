package io.github.nakulov.strata.sample.dagger.checkout

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutInput
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutRoute
import io.kotest.core.spec.style.BehaviorSpec

class CreateCheckoutContractSpec : BehaviorSpec({
    shouldReturnTest(
        expected = CheckoutRoute(productId = 1, quantity = 3),
        options = TestOptions(name = "контракт ведёт на оформление товара"),
    ) {
        createCheckoutContract().createRoute(CheckoutInput(productId = 1, quantity = 3))
    }
})
