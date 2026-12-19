package io.github.nakulov.strata.screen.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.navigation.command.CommandResult
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestSaver
import io.github.nakulov.strata.screen.fixture.news.NoActionsRouter
import io.github.nakulov.strata.screen.fixture.news.TestRouter
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewModel
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.news.ScreenNews
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class, StrataScreenHostApi::class)
class StrataViewModelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // viewModelScope работает на Dispatchers.Main: подмена — до создания ViewModel в теле спеки.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val events = mockk<ScreenTestEvents>(relaxUnitFun = true)
    val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
    val navigator = mockk<Navigator> {
        every { execute(NavigationCommand.Pop()) } returns CommandResult.Executed
    }
    val router = TestRouter(navigator, logger)
    val feature = ScreenTestFeature(initialCount = VIEW_MODEL_INITIAL_COUNT, saver = ScreenTestSaver())
    val viewModel = TestViewModel(feature, events)

    given(name = "подключение после убийства процесса") {
        val sourceHandle = SavedStateHandle()
        val sourceEvents = mockk<ScreenTestEvents>(relaxUnitFun = true)
        val source = TestViewModel(
            ScreenTestFeature(initialCount = VIEW_MODEL_SAVED_COUNT, saver = ScreenTestSaver()),
            sourceEvents,
        )
        source.connect(
            handle = sourceHandle,
            router = router,
            logger = logger,
        )
        `when` {
            val restoredHandle = SavedStateHandle.createHandle(
                restoredState = sourceHandle.savedStateProvider()
                    .saveState(),
                defaultState = null,
            )
            viewModel.connect(
                handle = restoredHandle,
                router = router,
                logger = logger,
            )
            then {
                verifySequence { events.onCreate(count = VIEW_MODEL_SAVED_COUNT) }
            }
        }
    }
    given(name = "повторное подключение") {
        `when` {
            viewModel.connect(
                handle = SavedStateHandle(),
                router = router,
                logger = logger,
            )
            viewModel.connect(
                handle = SavedStateHandle(),
                router = router,
                logger = logger,
            )
            then {
                verifySequence { events.onCreate(count = VIEW_MODEL_INITIAL_COUNT) }
            }
        }
    }
    given(name = "фича запущена при подключении") {
        `when` {
            viewModel.connect(
                handle = SavedStateHandle(),
                router = router,
                logger = logger,
            )
            feature.accept(ScreenTestAction.Count(value = VIEW_MODEL_SAVED_COUNT))
            then {
                feature.state
                    .value shouldBe VIEW_MODEL_SAVED_COUNT
            }
        }
    }
    given(name = "показ, скрытие, повторы и снова показ") {
        `when` {
            viewModel.dispatchVisible()
            viewModel.dispatchHidden(VisibilityReason.AppForeground)
            viewModel.dispatchHidden(VisibilityReason.Navigation)
            viewModel.dispatchVisible()
            viewModel.dispatchVisible()
            then {
                verifySequence {
                    events.onVisible(VisibilityReason.Navigation)
                    events.onHidden(VisibilityReason.AppForeground)
                    events.onVisible(VisibilityReason.AppForeground)
                }
            }
        }
    }
    given(name = "News фичи разводятся по получателям") {
        `when` {
            viewModel.connect(
                handle = SavedStateHandle(),
                router = router,
                logger = logger,
            )
            viewModel.emit(ScreenTestNews.Opened(command = NavigationCommand.Pop()))
            viewModel.emit(ScreenTestNews.Counted(count = VIEW_MODEL_COUNTED_COUNT))
            viewModel.emit(ScreenTestNews.Shown(count = VIEW_MODEL_SAVED_COUNT))
            val event = runBlocking {
                viewModel.events
                    .first()
            }
            then {
                verifySequence { navigator.execute(NavigationCommand.Pop()) }
                verifySequence { logger.warn(VIEW_MODEL_UNHANDLED_NEWS) }
                event shouldBe ScreenTestNews.Shown(count = VIEW_MODEL_SAVED_COUNT)
            }
        }
    }
    given(name = "повторное подключение заменяет Router") {
        val nextNavigator = mockk<Navigator> {
            every { execute(NavigationCommand.Pop()) } returns CommandResult.Executed
        }
        `when` {
            viewModel.connect(
                handle = SavedStateHandle(),
                router = router,
                logger = logger,
            )
            viewModel.connect(
                handle = SavedStateHandle(),
                router = TestRouter(nextNavigator, logger),
                logger = logger,
            )
            viewModel.emit(ScreenTestNews.Opened(command = NavigationCommand.Pop()))
            then {
                verifySequence { nextNavigator.execute(NavigationCommand.Pop()) }
                confirmVerified(navigator)
            }
        }
    }
    given(name = "accept после отмены viewModelScope") {
        viewModel.connect(
            handle = SavedStateHandle(),
            router = router,
            logger = logger,
        )
        viewModel.viewModelScope
            .cancel()
        `when` {
            feature.accept(ScreenTestAction.Count(value = VIEW_MODEL_SAVED_COUNT))
            then {
                verifySequence { logger.warn(VIEW_MODEL_CANCELLED_ACCEPT) }
            }
        }
    }
    given(name = "общую фичу при подключении экран не запускает") {
        val shared = ScreenTestFeature(initialCount = VIEW_MODEL_INITIAL_COUNT)
        val step = SharedFeatureViewModel(
            registered = listOf(feature),
            shared = listOf(shared),
            feature1 = feature,
            feature2 = shared,
        )
        `when` {
            step.connect(
                handle = SavedStateHandle(),
                router = NoNavigationRouter(logger),
                logger = logger,
            )
            shared.accept(ScreenTestAction.Count(value = VIEW_MODEL_SAVED_COUNT))
            then {
                // Wish ждёт в очереди, пока фичу не запустит контейнер.
                shared.state
                    .value shouldBe VIEW_MODEL_INITIAL_COUNT
            }
        }
    }
    given(name = "News общей фичи остаются контейнеру") {
        val newsConsumer = mockk<(ScreenNews) -> Unit>(relaxed = true)
        val containerScope = CoroutineScope(UnconfinedTestDispatcher())
        val shared = ScreenTestFeature(initialCount = VIEW_MODEL_INITIAL_COUNT)
        val step = SharedFeatureViewModel(
            registered = emptyList(),
            shared = listOf(shared),
            feature1 = shared,
            feature2 = shared,
        )
        shared.start(containerScope)
        `when` {
            step.connect(
                handle = SavedStateHandle(),
                router = NoNavigationRouter(logger),
                logger = logger,
            )
            shared.accept(ScreenTestAction.Emit(ScreenTestNews.Stray(count = VIEW_MODEL_COUNTED_COUNT)))
            // Контейнер подписан после экрана: подписка экрана забрала бы News раньше.
            shared.news
                .onEach { news -> newsConsumer(news) }
                .launchIn(containerScope)
            containerScope.cancel()
            then {
                verifySequence { newsConsumer(ScreenTestNews.Stray(count = VIEW_MODEL_COUNTED_COUNT)) }
            }
        }
    }
    // Ошибка в корутине viewModelScope приходит в runTest через обработчик kotlinx-coroutines-test.
    shouldThrowWithMessageTest<IllegalStateException>(message = VIEW_MODEL_FOREIGN_EVENT) {
        runTest {
            viewModel.connect(
                handle = SavedStateHandle(),
                router = router,
                logger = logger,
            )
            viewModel.emit(ScreenTestNews.Foreign(count = VIEW_MODEL_FOREIGN_COUNT))
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(
        message = VIEW_MODEL_NO_EVENTS_FOREIGN,
        options = TestOptions(name = "экран без событий получил событие View"),
    ) {
        val noEvents = NoEventsViewModel(ScreenTestFeature(initialCount = VIEW_MODEL_INITIAL_COUNT))
        runTest {
            noEvents.connect(
                handle = SavedStateHandle(),
                router = NoActionsRouter(navigator, logger),
                logger = logger,
            )
            noEvents.emit(ScreenTestNews.Shown(count = VIEW_MODEL_FOREIGN_COUNT))
        }
    }
})
