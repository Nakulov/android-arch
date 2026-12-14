package io.github.nakulov.strata.core.actor

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.fixture.FIRST_ID
import io.github.nakulov.strata.core.fixture.INITIAL_STATE
import io.github.nakulov.strata.core.fixture.SECOND_ID
import io.github.nakulov.strata.core.fixture.TestAction
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class ActorSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val loadFunction = mockk<(TestAction.Load) -> Flow<Int>>()
    val loadErrorFunction = mockk<(Throwable) -> Int?>()
    val failHandler = mockk<Handler<TestAction.Fail, Int, Int>> {
        every { strategy } returns Strategy.Merge
    }
    val effectConsumer = mockk<(Int) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val castFunction = mockk<(TestAction) -> TestAction.Fail>()
    val mergeActor = makeActor(
        loadStrategy = Strategy.Merge,
        loadFunction = loadFunction,
        loadErrorFunction = loadErrorFunction,
        failHandler = failHandler,
    )

    given(name = "Latest: второй Load, пока первый выполняется") {
        every { loadFunction(TestAction.Load(id = FIRST_ID)) } returns makeDelayedFlow(FIRST_ID, SHORT_DELAY)
        every { loadFunction(TestAction.Load(id = SECOND_ID)) } returns makeDelayedFlow(SECOND_ID, SHORT_DELAY)
        val actor = makeActor(
            loadStrategy = Strategy.Latest,
            loadFunction = loadFunction,
            loadErrorFunction = loadErrorFunction,
            failHandler = failHandler,
        )
        `when` {
            runTest {
                val actionConsumer = actor.createActionConsumer(backgroundScope, effectConsumer)
                actionConsumer(TestAction.Load(id = FIRST_ID), INITIAL_STATE)
                runCurrent()
                actionConsumer(TestAction.Load(id = SECOND_ID), INITIAL_STATE)
                advanceTimeBy(SHORT_DELAY)
                runCurrent()
            }
            then {
                verifySequence { effectConsumer(SECOND_ID) }
                confirmVerified(loadErrorFunction)
            }
        }
    }
    withGivens(
        nameFn = { case -> "${case.arg1}: второй Load короче первого" },
        case(
            arg1 = Strategy.Sequential,
            arg2 = FIRST_ID,
            arg3 = SECOND_ID,
        ),
        case(
            arg1 = Strategy.Merge,
            arg2 = SECOND_ID,
            arg3 = FIRST_ID,
        ),
    ) { strategy, firstEffect, secondEffect ->
        every { loadFunction(TestAction.Load(id = FIRST_ID)) } returns makeDelayedFlow(FIRST_ID, LONG_DELAY)
        every { loadFunction(TestAction.Load(id = SECOND_ID)) } returns makeDelayedFlow(SECOND_ID, SHORT_DELAY)
        val actor = makeActor(
            loadStrategy = strategy,
            loadFunction = loadFunction,
            loadErrorFunction = loadErrorFunction,
            failHandler = failHandler,
        )
        `when` {
            runTest {
                val actionConsumer = actor.createActionConsumer(backgroundScope, effectConsumer)
                actionConsumer(TestAction.Load(id = FIRST_ID), INITIAL_STATE)
                actionConsumer(TestAction.Load(id = SECOND_ID), INITIAL_STATE)
                advanceTimeBy(TOTAL_DELAY)
                runCurrent()
            }
            then {
                verifySequence {
                    effectConsumer(firstEffect)
                    effectConsumer(secondEffect)
                }
            }
        }
    }
    given(name = "обработчик-лямбда упал, onError вернул Effect") {
        val error = IllegalStateException(FAIL_MESSAGE)
        every { loadFunction(TestAction.Load(id = FIRST_ID)) } returns makeFailingFlow(error)
        every { loadErrorFunction(error) } returns ERROR_EFFECT
        `when` {
            runTest {
                val actionConsumer = mergeActor.createActionConsumer(backgroundScope, effectConsumer)
                actionConsumer(TestAction.Load(id = FIRST_ID), INITIAL_STATE)
                runCurrent()
            }
            then {
                verifySequence { effectConsumer(ERROR_EFFECT) }
            }
        }
    }
    given(name = "обработчик-класс упал, onError вернул null") {
        val error = IllegalStateException(FAIL_MESSAGE)
        every { failHandler.handle(TestAction.Fail, INITIAL_STATE) } returns makeFailingFlow(error)
        every { failHandler.onError(TestAction.Fail, error) } returns null
        shouldThrowWithMessageTest<IllegalStateException>(message = FAIL_MESSAGE) {
            runTest {
                val actionConsumer = mergeActor.createActionConsumer(backgroundScope, effectConsumer)
                actionConsumer(TestAction.Fail, INITIAL_STATE)
                runCurrent()
            }
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = "Нет обработчика для Ambiguous") {
        val actionConsumer = mergeActor.createActionConsumer(TestScope(), effectConsumer)
        actionConsumer(TestAction.Ambiguous, INITIAL_STATE)
    }
    shouldThrowWithMessageTest<IllegalArgumentException>(message = "Второй обработчик для Fail") {
        mergeActor.register(
            TestAction.Fail::class,
            failHandler,
            castFunction,
        )
    }
})
