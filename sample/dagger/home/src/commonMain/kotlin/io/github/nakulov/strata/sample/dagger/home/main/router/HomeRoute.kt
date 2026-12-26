package io.github.nakulov.strata.sample.dagger.home.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут главного экрана с разделами магазина: с него приложение начинает работу. */
@Serializable
@SerialName("home")
data object HomeRoute : Route
