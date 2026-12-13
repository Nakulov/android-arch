package io.github.nakulov.strata.screen.test.fixture.feature

import io.github.nakulov.strata.core.Action
import io.github.nakulov.strata.core.Wish

sealed interface SampleAction : Action {

    data class Count(
        val value: Int,
    ) : SampleAction, Wish

    data class Emit(
        val news: SampleNews,
    ) : SampleAction, Wish
}
