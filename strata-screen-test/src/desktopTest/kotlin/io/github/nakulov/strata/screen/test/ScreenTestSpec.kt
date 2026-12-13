package io.github.nakulov.strata.screen.test

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldThrowTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.test.fixture.feature.SampleFeature
import io.github.nakulov.strata.screen.test.fixture.feature.SampleNews
import io.github.nakulov.strata.screen.test.fixture.viewmodel.SampleEvents
import io.github.nakulov.strata.screen.test.fixture.viewmodel.SampleRouter
import io.github.nakulov.strata.screen.test.fixture.viewmodel.SampleViewModel
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.EmptyCoroutineContext

class ScreenTestSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val sampleEvents = mockk<SampleEvents>(relaxUnitFun = true)
    val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
    val navigator = RecordingNavigator()
    val router = SampleRouter(navigator, logger)

    given(name = "создание, видимость, состояние, событие и навигация") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = {
                    SampleViewModel(
                        SampleFeature(initialCount = SAMPLE_INITIAL_COUNT),
                        sampleEvents,
                    )
                },
            ) {
                create()
                visible()
                viewModel.count(value = SAMPLE_COUNT)
                viewModel.emit(SampleNews.Shown(count = SAMPLE_COUNT))
                viewModel.emit(SampleNews.Opened(command = NavigationCommand.Pop()))
                hidden(VisibilityReason.AppForeground)
            }
            then {
                snapshot shouldBe makeShownSnapshot()
                verifySequence {
                    sampleEvents.onCreate(count = SAMPLE_INITIAL_COUNT)
                    sampleEvents.onVisible(VisibilityReason.Navigation)
                    sampleEvents.onHidden(VisibilityReason.AppForeground)
                }
                navigator.commands shouldBe listOf(NavigationCommand.Pop())
            }
        }
    }
    val viewModelSupplier = {
        SampleViewModel(
            SampleFeature(initialCount = SAMPLE_INITIAL_COUNT),
            sampleEvents,
        )
    }

    shouldThrowWithMessageTest<IllegalStateException>(
        message = SAMPLE_SCENARIO_FAILED,
        options = TestOptions(name = "сценарий упал: ошибка доходит до теста"),
    ) {
        runScreenTest(
            router = router,
            logger = logger,
            viewModelSupplier = viewModelSupplier,
        ) {
            error(SAMPLE_SCENARIO_FAILED)
        }
    }
    // Main без подмены бросает: после падения сценария подмена не должна утечь в соседние тесты.
    shouldThrowTest<IllegalStateException>(options = TestOptions(name = "сценарий упал: Main сброшен")) {
        runCatching {
            runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = viewModelSupplier,
            ) {
                error(SAMPLE_SCENARIO_FAILED)
            }
        }
        Dispatchers.Main.isDispatchNeeded(EmptyCoroutineContext)
    }
    given(name = "видимость после убийства процесса") {
        `when` {
            runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = viewModelSupplier,
            ) {
                create()
                visible()
                saveAndRecreate()
                visible()
            }
            then {
                verifySequence {
                    sampleEvents.onCreate(count = SAMPLE_INITIAL_COUNT)
                    sampleEvents.onVisible(VisibilityReason.Navigation)
                    sampleEvents.onCreate(count = SAMPLE_INITIAL_COUNT)
                    sampleEvents.onVisible(VisibilityReason.Navigation)
                }
            }
        }
    }
    given(name = "убийство процесса") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = {
                    SampleViewModel(
                        SampleFeature(initialCount = SAMPLE_INITIAL_COUNT),
                        sampleEvents,
                    )
                },
            ) {
                create()
                viewModel.count(value = SAMPLE_COUNT)
                saveAndRecreate()
            }
            then {
                snapshot shouldBe makeRestoredSnapshot()
                verifySequence {
                    sampleEvents.onCreate(count = SAMPLE_INITIAL_COUNT)
                    sampleEvents.onCreate(count = SAMPLE_COUNT)
                }
            }
        }
    }
})
