package io.github.nakulov.strata.sample.app.desktop

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Страница в окне теста: спеки окон проверяют код приложения и от примера «окна» не зависят. */
@Serializable
@SerialName("test_window_page")
data class WindowTestRoute(
    @SerialName("number")
    val number: Int,
) : Route
