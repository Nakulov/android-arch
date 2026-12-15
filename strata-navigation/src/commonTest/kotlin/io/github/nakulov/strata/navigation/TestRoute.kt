package io.github.nakulov.strata.navigation

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface TestRoute : Route {

    @Serializable
    @SerialName("home")
    data object Home : TestRoute

    @Serializable
    @SerialName("item")
    data class Item(
        @SerialName("id")
        val id: Long,
    ) : TestRoute

    @Serializable
    @SerialName("picker")
    data object Picker : TestRoute, ResultRoute<TestResult>

    @Serializable
    @SerialName("tabs")
    data object Tabs : TestRoute

    @Serializable
    @SerialName("feed")
    data object Feed : TestRoute

    @Serializable
    @SerialName("profile")
    data object Profile : TestRoute

    @Serializable
    @SerialName("flow")
    data class Flow(
        @SerialName("item_id")
        val itemId: Long,
    ) : TestRoute,
        ResultRoute<TestResult>
}
