package io.github.nakulov.strata.core.test

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.processor.Reaction

class StepFeature(
    actor: Actor<StepAction, Int, Int>,
) : Feature<StepAction, Int, Int, Int>(
    initialState = 0,
    actor = actor,
    reducer = { _, effect -> effect },
    postProcessor = { _, effect -> listOf(Reaction.Out(news = effect)) },
)
