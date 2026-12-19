package io.github.nakulov.strata.sample.picker.main.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class PickerViewState(
    val colors: List<String>,
    val selected: String? = null,
) : ViewState
