package io.github.nakulov.strata.sample.list.detail.shell.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут примера «список и деталь»: контейнер с двумя вкладками. */
@Serializable
@SerialName("list_detail")
data object ListDetailRoute : Route
