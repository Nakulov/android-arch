package io.github.nakulov.strata.screen.fixture.view

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.fixture.news.ScreenTestResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Без @Serializable: родитель не корень сериализации — Screens сохраняет маршруты полиморфно по классам экранов.
sealed interface ScreenTestRoute : Route {

    @Serializable
    @SerialName("home")
    data object Home : ScreenTestRoute

    @Serializable
    @SerialName("next")
    data object Next : ScreenTestRoute, ResultRoute<ScreenTestResult>

    @Serializable
    @SerialName("picker")
    data object Picker : ScreenTestRoute, ResultRoute<ScreenTestResult>

    @Serializable
    @SerialName("container")
    data object Container : ScreenTestRoute

    @Serializable
    @SerialName("second_tab")
    data object SecondTab : ScreenTestRoute
}
