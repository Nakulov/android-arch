package io.github.nakulov.strata.screen.host

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.SavedStateHandle
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.news.TestRouter
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewModel
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.github.nakulov.strata.screen.visibility.HideReasonSource
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ActivityConnectionSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // viewModelScope работает на Dispatchers.Main: подмена — до создания ViewModel в теле спеки.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val events = mockk<ScreenTestEvents>(relaxUnitFun = true)
    val logger = mockk<StrataScreenLogger>()
    val navigator = mockk<Navigator>()
    val reasonSource = mockk<HideReasonSource>()
    // Lifecycle Activity меняет состояние до рассылки: на ON_STOP Activity уже не STARTED.
    val hostLifecycle = mockk<Lifecycle> {
        every { currentState } returns Lifecycle.State.CREATED
    }
    val lifecycleConsumer = slot<(Lifecycle.Event) -> Unit>()
    val port = mockk<ActivityPort> {
        every { getSavedStateHandle() } returns SavedStateHandle()
        every { getHideReasonSource() } returns reasonSource
        every { lifecycle } returns hostLifecycle
        justRun { observeLifecycle(capture(lifecycleConsumer)) }
    }
    val createdAction = mockk<() -> Unit>(relaxed = true)
    val viewModel = TestViewModel(ScreenTestFeature(initialCount = CONNECTION_INITIAL_COUNT), events)
    val connection = ActivityConnection(port)

    given(name = "холодный старт") {
        `when` {
            connection.connect(
                viewModel = viewModel,
                router = TestRouter(navigator, logger),
                logger = logger,
                createdAction = createdAction,
            )
            lifecycleConsumer.captured(Lifecycle.Event.ON_START)
            then {
                verifySequence {
                    events.onCreate(count = CONNECTION_INITIAL_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                }
            }
        }
    }
    given(name = "порядок связки") {
        `when` {
            connection.connect(
                viewModel = viewModel,
                router = TestRouter(navigator, logger),
                logger = logger,
                createdAction = createdAction,
            )
            then {
                verifySequence {
                    port.getSavedStateHandle()
                    port.getHideReasonSource()
                    port.lifecycle
                    port.observeLifecycle(any())
                    createdAction()
                }
            }
        }
    }
    given(name = "поворот") {
        val rotatedNavigator = mockk<Navigator> {
            every { execute(NavigationCommand.Pop()) } returns CommandResult.Executed
        }
        val rotatedConsumer = slot<(Lifecycle.Event) -> Unit>()
        val rotatedPort = mockk<ActivityPort> {
            every { getSavedStateHandle() } returns SavedStateHandle()
            every { getHideReasonSource() } returns reasonSource
            every { lifecycle } returns hostLifecycle
            justRun { observeLifecycle(capture(rotatedConsumer)) }
        }
        every { reasonSource.getStopReason() } returns VisibilityReason.ConfigurationChange
        connection.connect(
            viewModel = viewModel,
            router = TestRouter(navigator, logger),
            logger = logger,
            createdAction = createdAction,
        )
        lifecycleConsumer.captured(Lifecycle.Event.ON_START)
        lifecycleConsumer.captured(Lifecycle.Event.ON_STOP)
        `when` {
            ActivityConnection(rotatedPort).connect(
                viewModel = viewModel,
                router = TestRouter(rotatedNavigator, logger),
                logger = logger,
                createdAction = createdAction,
            )
            rotatedConsumer.captured(Lifecycle.Event.ON_START)
            viewModel.emit(ScreenTestNews.Opened(command = NavigationCommand.Pop()))
            then {
                verifySequence {
                    events.onCreate(count = CONNECTION_INITIAL_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onHidden(VisibilityReason.ConfigurationChange)
                    events.onVisible(VisibilityReason.ConfigurationChange)
                    rotatedNavigator.execute(NavigationCommand.Pop())
                }
                confirmVerified(navigator)
            }
        }
    }
    withGivens(
        nameFn = { case -> "Activity остановлена: ${case.arg1}" },
        case(arg1 = VisibilityReason.Navigation),
        case(arg1 = VisibilityReason.AppForeground),
        case(arg1 = VisibilityReason.ConfigurationChange),
    ) { reason ->
        every { reasonSource.getStopReason() } returns reason
        `when` {
            connection.connect(
                viewModel = viewModel,
                router = TestRouter(navigator, logger),
                logger = logger,
                createdAction = createdAction,
            )
            lifecycleConsumer.captured(Lifecycle.Event.ON_START)
            lifecycleConsumer.captured(Lifecycle.Event.ON_STOP)
            then {
                verifySequence {
                    events.onCreate(count = CONNECTION_INITIAL_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onHidden(reason)
                }
            }
        }
    }
})
