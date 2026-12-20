package io.github.nakulov.strata.sample.home

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут пункта в тестах: модуль не зависит от примеров, которые открывает. */
@Serializable
@SerialName("test_home_item")
data class HomeTestRoute(
    @SerialName("number")
    val number: Int,
) : Route
