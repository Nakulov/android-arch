package io.github.nakulov.strata.screen.test

import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.ViewState

/** Что видит View в конце сценария `runScreenTest`: состояние и события по порядку с начала сценария. */
public data class ScreenSnapshot<STATE : ViewState, EVENT : ViewNews>(
    public val viewState: STATE,
    public val events: List<EVENT>,
)
