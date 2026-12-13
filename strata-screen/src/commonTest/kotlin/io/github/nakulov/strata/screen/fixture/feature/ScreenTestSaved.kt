package io.github.nakulov.strata.screen.fixture.feature

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ScreenTestSaved(
    @SerialName("count")
    val count: Int,
)
