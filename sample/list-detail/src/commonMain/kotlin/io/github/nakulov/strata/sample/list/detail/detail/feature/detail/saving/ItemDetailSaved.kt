package io.github.nakulov.strata.sample.list.detail.detail.feature.detail.saving

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ItemDetailSaved(
    @SerialName("count")
    val count: Int,
)
