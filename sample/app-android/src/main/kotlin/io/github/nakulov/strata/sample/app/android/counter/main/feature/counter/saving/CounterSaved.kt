package io.github.nakulov.strata.sample.app.android.counter.main.feature.counter.saving

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class CounterSaved(
    @SerialName("count")
    val count: Int,
)
