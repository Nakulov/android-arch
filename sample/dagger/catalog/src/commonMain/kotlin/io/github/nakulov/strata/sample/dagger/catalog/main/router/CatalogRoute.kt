package io.github.nakulov.strata.sample.dagger.catalog.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Маршрут каталога: с него приложение начинает работу. */
@Serializable
@SerialName("catalog")
data object CatalogRoute : Route
