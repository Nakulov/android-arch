package io.github.nakulov.strata.sample.counter.main

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Маршрут выбора числа в UI-тесте: в приложении экран выбора даёт само приложение.
@Serializable
@SerialName("counter_test_picker")
internal data object CounterPickerTestRoute : ResultRoute<CounterPickerResult>
