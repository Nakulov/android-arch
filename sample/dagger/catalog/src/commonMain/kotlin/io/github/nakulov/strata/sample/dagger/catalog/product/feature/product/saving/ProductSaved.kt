package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.saving

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ProductSaved(
    @SerialName("quantity")
    val quantity: Int,
)
