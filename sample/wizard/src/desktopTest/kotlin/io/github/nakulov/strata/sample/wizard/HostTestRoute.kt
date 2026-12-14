package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Маршрут экрана под мастером в UI-тесте: мастер отдаёт ему результат.
@Serializable
@SerialName("wizard_test_host")
internal data object HostTestRoute : Route
