package io.github.nakulov.strata.sample.palette.main.feature.palette.model

// Выбранный цвет; null — не выбран. Не сохраняется: пример показывает связь модулей, сохранение — пример мастера.
internal data class PaletteState(
    val color: String? = null,
)
