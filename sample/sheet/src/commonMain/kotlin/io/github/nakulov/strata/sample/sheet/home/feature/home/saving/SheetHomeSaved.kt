package io.github.nakulov.strata.sample.sheet.home.feature.home.saving

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SheetHomeSaved(
    @SerialName("count")
    val count: Int? = null,
)
