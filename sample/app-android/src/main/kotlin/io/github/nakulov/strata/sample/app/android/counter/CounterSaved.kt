package io.github.nakulov.strata.sample.app.android.counter

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CounterSaved(
    @SerialName("count")
    val count: Int,
)
