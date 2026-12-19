package io.github.nakulov.strata.sample.tabs.page.feature.page.saving

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class PageSaved(
    @SerialName("count")
    val count: Int,
)
