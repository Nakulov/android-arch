package io.github.nakulov.strata.core.actor

import io.github.nakulov.strata.core.fixture.TestAction
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

const val ERROR_EFFECT = -1
const val SHORT_DELAY = 100L
const val LONG_DELAY = 200L
const val TOTAL_DELAY = 300L
const val FAIL_MESSAGE = "сбой обработчика"

fun makeActor(
    loadStrategy: Strategy,
    loadFunction: (TestAction.Load) -> Flow<Int>,
    loadErrorFunction: (Throwable) -> Int?,
    failHandler: Handler<TestAction.Fail, Int, Int>,
): Actor<TestAction, Int, Int> {
    return object : Actor<TestAction, Int, Int>() {

        init {
            on<TestAction.Load>(loadStrategy, loadErrorFunction) { load, _ -> loadFunction(load) }
            handle(failHandler)
        }
    }
}

fun makeDelayedFlow(effect: Int, delayMillis: Long): Flow<Int> {
    return flow {
        delay(delayMillis)
        emit(effect)
    }
}

fun makeFailingFlow(error: Throwable): Flow<Int> {
    return flow { throw error }
}
