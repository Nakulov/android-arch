package io.github.nakulov.strata.sample.picker.api

/** Вход выбора цвета: [selected] — текущий цвет вызывающего, `null` — не выбран. */
data class PickerInput(
    val selected: String? = null,
)
