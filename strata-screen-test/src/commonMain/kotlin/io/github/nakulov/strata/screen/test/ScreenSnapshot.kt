package io.github.nakulov.strata.screen.test

import io.github.nakulov.strata.screen.news.ViewNews
import io.github.nakulov.strata.screen.view.ViewState

/**
 * Что View увидела к концу сценария [runScreenTest].
 *
 * @param STATE состояние View
 * @param EVENT события View
 * @property viewState последнее состояние
 * @property events все события по порядку с начала сценария, включая события до `saveAndRecreate`
 */
public data class ScreenSnapshot<STATE : ViewState, EVENT : ViewNews>(
    public val viewState: STATE,
    public val events: List<EVENT>,
)
