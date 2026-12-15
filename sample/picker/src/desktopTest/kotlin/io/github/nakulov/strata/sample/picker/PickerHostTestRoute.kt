package io.github.nakulov.strata.sample.picker

import io.github.nakulov.strata.navigation.Route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Маршрут экрана под выбором в UI-тесте: выбор отдаёт ему результат.
@Serializable
@SerialName("picker_test_host")
internal data object PickerHostTestRoute : Route
