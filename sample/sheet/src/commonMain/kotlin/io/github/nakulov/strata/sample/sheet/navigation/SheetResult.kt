package io.github.nakulov.strata.sample.sheet.navigation

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Результат sheet экрану под ним: до скольких досчитали. */
@Serializable
@SerialName("sheet_result")
data class SheetResult(
    @SerialName("count")
    val count: Int,
) : NavigationResult
