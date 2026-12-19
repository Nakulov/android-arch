package io.github.nakulov.strata.sample.windows.main.feature.windows.saving

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class WindowsSaved(
    @SerialName("text")
    val text: String,
)
