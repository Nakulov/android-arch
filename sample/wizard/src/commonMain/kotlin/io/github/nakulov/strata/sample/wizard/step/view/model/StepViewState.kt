package io.github.nakulov.strata.sample.wizard.step.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class StepViewState(
    val title: String,
    val marks: Int,
    val isLast: Boolean,
) : ViewState
