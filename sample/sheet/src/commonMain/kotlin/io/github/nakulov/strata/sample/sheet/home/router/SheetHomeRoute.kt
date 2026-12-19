package io.github.nakulov.strata.sample.sheet.home.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут примера «sheet»: экран, который открывает sheet и показывает его результат. */
@Serializable
@SerialName("sheet_home")
data object SheetHomeRoute : Route
