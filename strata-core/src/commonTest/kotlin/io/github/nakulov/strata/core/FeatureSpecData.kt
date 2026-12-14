package io.github.nakulov.strata.core

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.core.fixture.TestAction
import kotlinx.coroutines.flow.Flow

const val RELOADED_EFFECT = 10

fun makeFeatureActor(
    loadFunction: (TestAction.Load) -> Flow<Int>,
    reloadFunction: (Int) -> Flow<Int>,
): Actor<TestAction, Int, Int> {
    return object : Actor<TestAction, Int, Int>() {

        init {
            on<TestAction.Load>(Strategy.Merge, errorFunction = { null }) { load, _ -> loadFunction(load) }
            on<TestAction.Reload>(Strategy.Merge, errorFunction = { null }) { _, state -> reloadFunction(state) }
        }
    }
}
