package io.github.nakulov.strata.sample.tabs.page.view.model

import io.github.nakulov.strata.screen.view.ViewState

internal data class PageViewState(
    val title: String,
    val depth: Int,
    val count: Int,
) : ViewState
