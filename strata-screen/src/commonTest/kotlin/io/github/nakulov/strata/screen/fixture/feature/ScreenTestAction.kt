package io.github.nakulov.strata.screen.fixture.feature

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.screen.news.ScreenNews

sealed interface ScreenTestAction : Action {

    data class Count(
        val value: Int,
    ) : ScreenTestAction, Wish

    data class Emit(
        val news: ScreenNews,
    ) : ScreenTestAction, Wish
}
