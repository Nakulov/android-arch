package io.github.nakulov.strata.screen.fixture.feature

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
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
    postProcessor = createReactions {
        on<ScreenTestAction.Emit> { emit, _ -> out(emit.news) }
    },
    saver = saver,
)
