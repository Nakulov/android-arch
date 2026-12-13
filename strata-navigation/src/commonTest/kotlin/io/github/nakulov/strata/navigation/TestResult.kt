package io.github.nakulov.strata.navigation

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface TestResult : NavigationResult {

    @Serializable
    @SerialName("picked")
    data class Picked(
        @SerialName("id")
        val id: Long,
    ) : TestResult
}
