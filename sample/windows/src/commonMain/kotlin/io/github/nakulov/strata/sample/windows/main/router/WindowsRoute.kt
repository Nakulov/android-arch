package io.github.nakulov.strata.sample.windows.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут примера «окна»: главный экран, с него открываются диалог, страница и новое окно. */
@Serializable
@SerialName("windows_home")
data object WindowsRoute : Route
