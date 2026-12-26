package io.github.nakulov.strata.sample.dagger.catalog.main.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("catalog")
internal data object CatalogRoute : Route
