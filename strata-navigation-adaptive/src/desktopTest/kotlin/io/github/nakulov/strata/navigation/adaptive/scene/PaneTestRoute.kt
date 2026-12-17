package io.github.nakulov.strata.navigation.adaptive.scene

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal sealed interface PaneTestRoute : Route {

    @Serializable
    @SerialName("tabs")
    data object Tabs : PaneTestRoute

    @Serializable
    @SerialName("mail")
    data object Mail : PaneTestRoute

    @Serializable
    @SerialName("archive")
    data object Archive : PaneTestRoute

    @Serializable
    @SerialName("letter")
    data class Letter(
        @SerialName("id")
        val id: Int,
    ) : PaneTestRoute

    @Serializable
    @SerialName("settings")
    data object Settings : PaneTestRoute

    @Serializable
    @SerialName("sheet")
    data object Sheet : PaneTestRoute
}
