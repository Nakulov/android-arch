package io.github.nakulov.strata.screen.fixture.news

import io.github.nakulov.strata.navigation.NavigationResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("screen_result")
data class ScreenTestResult(
    @SerialName("count")
    val count: Int,
) : NavigationResult
