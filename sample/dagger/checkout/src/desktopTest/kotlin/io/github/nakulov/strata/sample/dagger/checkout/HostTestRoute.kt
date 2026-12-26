package io.github.nakulov.strata.sample.dagger.checkout

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Маршрут экрана под оформлением в UI-тесте: он виден, когда оформление закрыто.
@Serializable
@SerialName("checkout_test_host")
internal data object HostTestRoute : Route
