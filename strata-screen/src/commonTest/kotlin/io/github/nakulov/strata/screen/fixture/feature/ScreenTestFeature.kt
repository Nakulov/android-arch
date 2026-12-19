package io.github.nakulov.strata.screen.fixture.feature

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.screen.news.ScreenNews

class ScreenTestFeature(
    initialCount: Int,
    saver: Saver<Int, *>? = null,
) : Feature<ScreenTestAction, Int, ScreenTestAction, ScreenNews>(
    initialState = initialCount,
    actor = ScreenTestActor(),
    reducer = { state, effect ->
        when (effect) {
            is ScreenTestAction.Count -> effect.value
            is ScreenTestAction.Emit -> state
        }
    },
    postProcessor = { _, effect ->
        when (effect) {
            is ScreenTestAction.Count -> emptyList()
            is ScreenTestAction.Emit -> listOf(Reaction.Out(effect.news))
        }
    },
    saver = saver,
)
