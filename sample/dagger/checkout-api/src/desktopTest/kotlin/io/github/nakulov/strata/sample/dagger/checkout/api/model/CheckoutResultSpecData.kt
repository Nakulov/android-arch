package io.github.nakulov.strata.sample.dagger.checkout.api.model

import io.github.nakulov.kotestkit.serialization.DefaultTestJson
import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

const val CHECKOUT_RESULT_RESOURCE = "checkout/checkout_result.json"

// Как в сохранённом дереве: результат — полиморфный NavigationResult, его имя — в поле type.
fun makeCheckoutResultJson(): Json {
    return Json(DefaultTestJson) {
        serializersModule = SerializersModule {
            polymorphic(NavigationResult::class) {
                subclass(CheckoutResult::class)
            }
        }
    }
}
