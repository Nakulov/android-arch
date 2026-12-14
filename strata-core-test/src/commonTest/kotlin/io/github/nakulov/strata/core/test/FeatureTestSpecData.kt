package io.github.nakulov.strata.core.test

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import kotlinx.coroutines.flow.flowOf

const val STEP_EFFECT = 3

fun makeStepActor(): Actor<StepAction, Int, Int> {
    return object : Actor<StepAction, Int, Int>() {

        init {
            on<StepAction.Continue>(Strategy.Merge, errorFunction = { null }) { _, _ -> flowOf(STEP_EFFECT) }
        }
    }
}
