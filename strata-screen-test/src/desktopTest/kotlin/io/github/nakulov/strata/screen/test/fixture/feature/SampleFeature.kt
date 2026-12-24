package io.github.nakulov.strata.screen.test.fixture.feature

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.processor.createReactions
import io.github.nakulov.strata.screen.news.ScreenNews

class SampleFeature(
    initialCount: Int,
) : Feature<SampleAction, Int, SampleAction, ScreenNews>(
    initialState = initialCount,
    actor = SampleActor(),
    reducer = { state, effect ->
        when (effect) {
            is SampleAction.Count -> effect.value
            is SampleAction.Emit -> state
        }
    },
    postProcessor = createReactions {
        on<SampleAction.Emit> { emit, _ -> out(emit.news) }
    },
    saver = SampleSaver(),
)
