package io.github.nakulov.strata.screen.fixture.feature

import io.github.nakulov.strata.core.Action
import io.github.nakulov.strata.core.Wish

sealed interface ScreenTestAction : Action {

    data class Count(
        val value: Int,
    ) : ScreenTestAction, Wish

    data class Emit(
        val news: ScreenTestNews,
    ) : ScreenTestAction, Wish
}
