package io.github.nakulov.strata.sample.list.detail.list.feature.list.saving

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ItemListSaved(
    @SerialName("filter")
    val filter: ItemFilter,
)
