package io.github.nakulov.strata.sample.session.main.router

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val PAYMENT_RESULT_RESOURCE = "session/payment_result.json"

// Как в сохранённом дереве: результат — полиморфный NavigationResult, его имя — в поле type.
fun makePaymentResultJson(): Json {
    return Json(DefaultTestJson) {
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
