package io.github.nakulov.strata.screen.viewmodel

import io.github.nakulov.strata.screen.view.ViewState

// Значения фич по порядку одной строкой: проверяет и значения, и их места.
data class ArityViewState(
    val values: String,
) : ViewState
