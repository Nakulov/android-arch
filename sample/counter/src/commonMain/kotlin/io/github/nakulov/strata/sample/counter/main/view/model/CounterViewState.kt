package io.github.nakulov.strata.sample.counter.main.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class CounterViewState(
    val count: Int,
    val visibilityLog: List<String>,
) : ViewState
