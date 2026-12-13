package io.github.nakulov.strata.screen.test.fixture.feature

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SampleSaved(
    @SerialName("count")
    val count: Int,
)
