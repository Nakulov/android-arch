package io.github.nakulov.strata.sample.app.desktop

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface DemoRoute : Route {

    @Serializable
    @SerialName("home")
    data object Home : DemoRoute

    @Serializable
    @SerialName("item")
    data class Item(
        @SerialName("id")
        val id: Long,
    ) : DemoRoute

    @Serializable
    @SerialName("picker")
    data object Picker : DemoRoute
}
