package io.github.nakulov.strata.sample.app.android.counter

import io.github.nakulov.strata.screen.view.ViewState

data class CounterViewState(
    val count: Int,
    val visibilityLog: List<String>,
) : ViewState
