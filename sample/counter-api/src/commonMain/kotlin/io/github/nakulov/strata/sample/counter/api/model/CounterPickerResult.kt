package io.github.nakulov.strata.sample.counter.api.model

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Число, выбранное для счётчика. */
@Serializable
@SerialName("counter_picked")
data class CounterPickerResult(
    @SerialName("id")
    val id: Long,
) : NavigationResult
