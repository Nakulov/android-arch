package io.github.nakulov.strata.screen.fixture.feature

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.Saver

class ScreenTestFeature(
    initialCount: Int,
    saver: Saver<Int, *>? = null,
) : Feature<ScreenTestAction, Int, ScreenTestAction, Nothing>(
    initialState = initialCount,
    actor = ScreenTestActor(),
    reducer = { _, effect ->
        when (effect) {
            is ScreenTestAction.Count -> effect.value
        }
    },
    saver = saver,
)
