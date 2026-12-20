package io.github.nakulov.strata.sample.home.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут главного экрана сэмплов: список примеров, который передало приложение. */
@Serializable
@SerialName("home")
data object HomeRoute : Route
