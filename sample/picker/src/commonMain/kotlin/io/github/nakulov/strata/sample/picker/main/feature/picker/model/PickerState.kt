package io.github.nakulov.strata.sample.picker.main.feature.picker.model

// Не сохраняется: selected приходит из маршрута, colors задаёт фича.
internal data class PickerState(
    val colors: List<String>,
    val selected: String? = null,
)
