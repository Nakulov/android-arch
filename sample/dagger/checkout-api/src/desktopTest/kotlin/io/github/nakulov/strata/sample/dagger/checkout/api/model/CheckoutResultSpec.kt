package io.github.nakulov.strata.sample.dagger.checkout.api.model

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.NavigationResult
import io.kotest.core.spec.style.BehaviorSpec

class CheckoutResultSpec : BehaviorSpec({
    // Незабранный результат попадает в сохранённое дерево: образец ловит смену формата.
    withJson(json = makeCheckoutResultJson()) {
        shouldDecodeTest<NavigationResult>(resource = CHECKOUT_RESULT_RESOURCE, expected = CheckoutResult)
        shouldEncodeTest<NavigationResult>(value = CheckoutResult, resource = CHECKOUT_RESULT_RESOURCE)
    }
})
