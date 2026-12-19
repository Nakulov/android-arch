package io.github.nakulov.strata.screen.test.fixture.feature

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.screen.news.ScreenNews

sealed interface SampleAction : Action {

    data class Count(
        val value: Int,
    ) : SampleAction, Wish

    data class Emit(
        val news: ScreenNews,
    ) : SampleAction, Wish
}
