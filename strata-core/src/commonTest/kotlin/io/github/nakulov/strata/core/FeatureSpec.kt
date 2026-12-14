package io.github.nakulov.strata.core

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.fixture.FIRST_ID
import io.github.nakulov.strata.core.fixture.INITIAL_STATE
import io.github.nakulov.strata.core.fixture.SECOND_ID
import io.github.nakulov.strata.core.fixture.TestAction
import io.github.nakulov.strata.core.fixture.TestFeature
import io.github.nakulov.strata.core.log.StrataCore
import io.github.nakulov.strata.core.log.StrataCoreLogger
import io.github.nakulov.strata.core.processor.PostProcessor
import io.github.nakulov.strata.core.processor.PreProcessor
import io.github.nakulov.strata.core.processor.Reaction
import io.github.nakulov.strata.core.saving.ENCODED_STATE
import io.github.nakulov.strata.core.saving.StateDecoder
import io.github.nakulov.strata.core.saving.StateEncoder
import io.github.nakulov.strata.core.saving.makeIdentitySaver
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.serializer

@OptIn(ExperimentalCoroutinesApi::class)
class FeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val loadFunction = mockk<(TestAction.Load) -> Flow<Int>>()
    val reloadFunction = mockk<(Int) -> Flow<Int>>()
    val preProcessor = mockk<PreProcessor<Int, Int, TestAction, Int>>()
    val postProcessor = mockk<PostProcessor<Int, Int, TestAction, Int>>()
    val newsConsumer = mockk<(Int) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val encoder = mockk<StateEncoder<String>>()
    val decoder = mockk<StateDecoder>()
    val logger = mockk<StrataCoreLogger>(relaxUnitFun = true)
    val actor = makeFeatureActor(loadFunction, reloadFunction)

    given(name = "два Load до старта и до подписки на News") {
        every { loadFunction(TestAction.Load(id = FIRST_ID)) } returns flowOf(FIRST_ID)
        every { loadFunction(TestAction.Load(id = SECOND_ID)) } returns flowOf(SECOND_ID)
        every { postProcessor.process(FIRST_ID, FIRST_ID) } returns listOf(Reaction.Out(news = FIRST_ID))
        every { postProcessor.process(SECOND_ID, SECOND_ID) } returns listOf(Reaction.Out(news = SECOND_ID))
        val feature = TestFeature(actor, postProcessor = postProcessor)
        `when` {
            feature.accept(TestAction.Load(id = FIRST_ID))
            feature.accept(TestAction.Load(id = SECOND_ID))
            runTest {
                feature.start(backgroundScope)
                runCurrent()
                backgroundScope.launch {
                    feature.news
                        .collect { news -> newsConsumer(news) }
                }
                runCurrent()
            }
            then {
                verifySequence {
                    newsConsumer(FIRST_ID)
                    newsConsumer(SECOND_ID)
                }
                feature.state
                    .value shouldBe SECOND_ID
            }
        }
    }
    given(name = "PreProcessor вернул Next, второй Effect уже в очереди") {
        every { loadFunction(TestAction.Load(id = FIRST_ID)) } returns flowOf(FIRST_ID)
        every { loadFunction(TestAction.Load(id = SECOND_ID)) } returns flowOf(SECOND_ID)
        every { reloadFunction(SECOND_ID) } returns flowOf(RELOADED_EFFECT)
        every { preProcessor.process(INITIAL_STATE, FIRST_ID) } returns listOf(
            Reaction.Next(action = TestAction.Reload),
        )
        every { preProcessor.process(FIRST_ID, SECOND_ID) } returns emptyList()
        every { preProcessor.process(SECOND_ID, RELOADED_EFFECT) } returns emptyList()
        val feature = TestFeature(actor, preProcessor = preProcessor)
        `when` {
            feature.accept(TestAction.Load(id = FIRST_ID))
            feature.accept(TestAction.Load(id = SECOND_ID))
            runTest {
                feature.start(backgroundScope)
                runCurrent()
            }
            then {
                verifySequence {
                    preProcessor.process(INITIAL_STATE, FIRST_ID)
                    preProcessor.process(FIRST_ID, SECOND_ID)
                    preProcessor.process(SECOND_ID, RELOADED_EFFECT)
                }
                feature.state
                    .value shouldBe RELOADED_EFFECT
            }
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = "Фича уже запущена: TestFeature") {
        val feature = TestFeature(actor)
        val scope = TestScope()
        feature.start(scope)
        feature.start(scope)
    }
    given(name = "accept после отмены scope") {
        val feature = TestFeature(actor)
        val scope = TestScope()
        feature.start(scope)
        scope.cancel()
        scope.advanceUntilIdle()
        mockkObject(StrataCore) {
            every { StrataCore.logger } returns logger
            `when` {
                feature.accept(TestAction.Load(id = FIRST_ID))
                scope.advanceUntilIdle()
                then {
                    feature.state
                        .value shouldBe INITIAL_STATE
                    confirmVerified(loadFunction)
                    verifySequence { logger.warn(message = "TestFeature: accept после отмены scope — Load(id=1)") }
                }
            }
        }
    }
    shouldReturnTest(expected = null, options = TestOptions(name = "saveState без Saver")) {
        TestFeature(actor).saveState(encoder)
    }
    given(name = "saveState с Saver") {
        every { encoder.encode(serializer<Int>(), INITIAL_STATE) } returns ENCODED_STATE
        shouldReturnTest(expected = ENCODED_STATE) {
            TestFeature(actor, saver = makeIdentitySaver()).saveState(encoder)
        }
    }
    given(name = "restoreState: сохранено FIRST_ID") {
        every { decoder.decode(serializer<Int>()) } returns FIRST_ID
        val feature = TestFeature(actor, saver = makeIdentitySaver())
        `when` {
            feature.restoreState(decoder)
            then {
                feature.state
                    .value shouldBe FIRST_ID
            }
        }
    }
    given(name = "restoreState без Saver") {
        val feature = TestFeature(actor)
        `when` {
            feature.restoreState(decoder)
            then {
                feature.state
                    .value shouldBe INITIAL_STATE
                confirmVerified(decoder)
            }
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = "Восстановление после запуска: TestFeature") {
        val feature = TestFeature(actor, saver = makeIdentitySaver())
        feature.start(TestScope())
        feature.restoreState(decoder)
    }
})
