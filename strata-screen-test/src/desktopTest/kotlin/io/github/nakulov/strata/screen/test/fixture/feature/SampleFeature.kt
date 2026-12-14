package io.github.nakulov.strata.screen.test.fixture.feature

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.Reaction

class SampleFeature(
    initialCount: Int,
) : Feature<SampleAction, Int, SampleAction, SampleNews>(
    initialState = initialCount,
    actor = SampleActor(),
    reducer = { state, effect ->
        when (effect) {
            is SampleAction.Count -> effect.value
            is SampleAction.Emit -> state
        }
    },
    postProcessor = { _, effect ->
        when (effect) {
            is SampleAction.Count -> emptyList()
            is SampleAction.Emit -> listOf(Reaction.Out(effect.news))
        }
    },
    saver = SampleSaver(),
)
