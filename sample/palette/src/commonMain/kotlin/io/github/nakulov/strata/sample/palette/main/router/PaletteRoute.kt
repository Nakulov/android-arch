package io.github.nakulov.strata.sample.palette.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут примера «между модулями»: палитра выбирает цвет в экране модуля `sample:picker` через контракт. */
@Serializable
@SerialName("palette")
data object PaletteRoute : Route
