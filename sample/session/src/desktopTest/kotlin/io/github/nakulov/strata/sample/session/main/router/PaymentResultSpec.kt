package io.github.nakulov.strata.sample.session.main.router

import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.strata.navigation.NavigationResult
import io.kotest.core.spec.style.BehaviorSpec

class PaymentResultSpec : BehaviorSpec({
    // Незабранный ответ лежит в сохранённом дереве: смена имени потеряла бы его после убийства процесса.
    withJson(json = makePaymentResultJson()) {
        shouldDecodeTest<NavigationResult>(resource = PAYMENT_RESULT_RESOURCE, expected = makePaymentResult())
        shouldEncodeTest<NavigationResult>(value = makePaymentResult(), resource = PAYMENT_RESULT_RESOURCE)
        shouldDecodeTest<NavigationResult>(
            resource = CANCELLED_PAYMENT_RESULT_RESOURCE,
            expected = makeCancelledPaymentResult(),
        )
        shouldEncodeTest<NavigationResult>(
            value = makeCancelledPaymentResult(),
            resource = CANCELLED_PAYMENT_RESULT_RESOURCE,
        )
    }
})
