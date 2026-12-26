package io.github.nakulov.strata.sample.dagger.home

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Маршрут экрана раздела в UI-тесте: настоящие разделы — в других модулях, экран показывает text.
@Serializable
@SerialName("home_test_section")
internal data class SectionTestRoute(
    @SerialName("text")
    val text: String,
) : Route
