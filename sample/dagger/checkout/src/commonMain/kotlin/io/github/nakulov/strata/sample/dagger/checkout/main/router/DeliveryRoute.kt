package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// У контейнера, а не в delivery/router: отступление от STRATA-SCREEN-4 согласовано в плане. Шаг открывает контейнер, а
// зависеть от шагов он не может (STRATA-SCREEN-8).
@Serializable
@SerialName("checkout_delivery")
internal data object DeliveryRoute : Route
