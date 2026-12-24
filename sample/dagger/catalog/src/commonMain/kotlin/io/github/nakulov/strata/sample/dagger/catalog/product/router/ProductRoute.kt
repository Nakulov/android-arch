package io.github.nakulov.strata.sample.dagger.catalog.product.router

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("product")
internal data class ProductRoute(
    @SerialName("id")
    val id: Long,
) : Route
