package io.github.nakulov.strata.sample.tabs.shell.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут примера «вкладки»: контейнер с двумя вкладками. */
@Serializable
@SerialName("tabs")
data object TabsRoute : Route
