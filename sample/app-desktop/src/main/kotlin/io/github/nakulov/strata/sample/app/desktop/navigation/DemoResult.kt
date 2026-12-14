package io.github.nakulov.strata.sample.app.desktop.navigation

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("picked")
data class DemoResult(
    @SerialName("id")
    private val id: Long,
) : NavigationResult
