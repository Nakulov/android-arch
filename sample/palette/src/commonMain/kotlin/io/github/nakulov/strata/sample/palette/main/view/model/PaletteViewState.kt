package io.github.nakulov.strata.sample.palette.main.view.model

import io.github.nakulov.strata.screen.view.ViewState

// Выбранный цвет; null — не выбран.
internal data class PaletteViewState(
    val color: String? = null,
) : ViewState
