package io.github.nakulov.strata.sample.app.android.navigation

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Без @Serializable: родитель не корень сериализации — Screens сохраняет маршруты полиморфно по классам экранов.
sealed interface DemoRoute : Route {

    @Serializable
    @SerialName("home")
    data object Home : DemoRoute

    @Serializable
    @SerialName("login")
    data object Login : DemoRoute

    @Serializable
    @SerialName("item")
    data class Item(
        @SerialName("id")
        val id: Long,
    ) : DemoRoute

    @Serializable
    @SerialName("picker")
    data object Picker : DemoRoute, ResultRoute<DemoResult>

    @Serializable
    @SerialName("counter_picker")
    data object CounterPicker : DemoRoute, ResultRoute<CounterPickerResult>

    @Serializable
    @SerialName("counter")
    data object Counter : DemoRoute
}
