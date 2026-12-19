package io.github.nakulov.strata.sample.counter.picker.router

import io.github.nakulov.strata.navigation.ResultRoute
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Имя — с префиксом модуля: Screens приложения держит маршруты всех примеров.
@Serializable
@SerialName("counter_picker")
internal data object CounterPickerRoute : ResultRoute<CounterPickerResult>
