package io.github.nakulov.strata.sample.app.android.navigation

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("picked")
data class DemoResult(
    @SerialName("id")
    val id: Long,
) : NavigationResult
