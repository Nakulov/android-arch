package io.github.nakulov.strata.sample.session.main.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val PAYMENT_RESULT_RESOURCE = "session/payment_result.json"
const val CANCELLED_PAYMENT_RESULT_RESOURCE = "session/payment_result_cancelled.json"

// Как в сохранённом дереве: результат — полиморфный NavigationResult, его имя — в поле type, null пишется явно.
fun makePaymentResultJson(): Json {
    return Json(DefaultTestJson) {
        explicitNulls = true
        serializersModule = SerializersModule {
            polymorphic(NavigationResult::class) {
                subclass(PaymentResult::class)
            }
        }
    }
}

fun makePaymentResult(): PaymentResult {
    return PaymentResult(paidOrderId = 7L)
}

fun makeCancelledPaymentResult(): PaymentResult {
    return PaymentResult(paidOrderId = null)
}
