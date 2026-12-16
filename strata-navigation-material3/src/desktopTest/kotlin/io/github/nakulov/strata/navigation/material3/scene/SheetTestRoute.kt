package io.github.nakulov.strata.navigation.material3.scene

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal sealed interface SheetTestRoute : Route {

    @Serializable
    @SerialName("home")
    data object Home : SheetTestRoute

    @Serializable
    @SerialName("under")
    data object Under : SheetTestRoute

    @Serializable
    @SerialName("sheet")
    data object Sheet : SheetTestRoute, ResultRoute<SheetTestResult>

    @Serializable
    @SerialName("dialog")
    data object Dialog : SheetTestRoute

    @Serializable
    @SerialName("upper_sheet")
    data object UpperSheet : SheetTestRoute
}
