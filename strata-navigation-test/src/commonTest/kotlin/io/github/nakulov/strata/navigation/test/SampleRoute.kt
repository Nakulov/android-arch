package io.github.nakulov.strata.navigation.test

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface SampleRoute : Route {

    @Serializable
    @SerialName("first")
    data object First : SampleRoute

    @Serializable
    @SerialName("second")
    data object Second : SampleRoute
}
