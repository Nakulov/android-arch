package io.github.nakulov.strata.sample.counter.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут счётчика: экран с сохранением, событием View и выбором числа в своём диалоге. */
@Serializable
@SerialName("counter")
data object CounterRoute : Route
