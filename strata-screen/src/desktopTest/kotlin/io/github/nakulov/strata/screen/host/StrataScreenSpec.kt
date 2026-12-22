package io.github.nakulov.strata.screen.host

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.test.process.TestProcess
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.news.ScreenTestResult
import io.github.nakulov.strata.screen.fixture.view.NoNavigationScreen
import io.github.nakulov.strata.screen.fixture.view.SCREEN_NEXT_LABEL
import io.github.nakulov.strata.screen.fixture.view.SCREEN_OPEN_LABEL
import io.github.nakulov.strata.screen.fixture.view.SCREEN_SHOW_LABEL
import io.github.nakulov.strata.screen.fixture.view.ScreenTestRoute
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.confirmVerified
import io.mockk.excludeRecords
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

// Каждый сценарий заканчивается снятием хоста (isShown = false): последнее onHidden(Navigation) — уход экрана.
@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class StrataScreenSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView (события на Dispatchers.Main.immediate) и viewModelScope; на десктопе его нет —
    // подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val events = mockk<ScreenTestEvents>(relaxUnitFun = true)
    val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
    // Лог — ключ remember в StrataScreen: Compose сравнивает его equals, это не вызов лога.
    excludeRecords { logger.equals(any()) }
    val navigationLogger = mockk<StrataNavigationLogger>(relaxUnitFun = true)
    val isShown = mutableStateOf(value = true)

    given(name = "экран открыт и снят") {
        val holder = makeTestHolder(makeTestScreen(events), navigationLogger)
        `when` {
            runComposeUiTest {
                setTestHost(holder, logger, isShown)
                waitForIdle()
                isShown.value = false
                waitForIdle()
            }
            then {
                verifySequence {
                    events.onCreate(count = SCREEN_INITIAL_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onHidden(VisibilityReason.Navigation)
                }
            }
        }
    }
    given(name = "первый кадр после убийства процесса") {
        val homeScreen = mutableStateOf(makeSavedTestScreen(events))
        val holder = makeProcessTestHolder(homeScreen, navigationLogger)
        val process = TestProcess()
        `when` {
            runComposeUiTest {
                setContent {
                    process.Content {
                        TestHost(
                            holder = holder,
                            logger = logger,
                            isShown = true,
                        )
                    }
                }
                runOnIdle {
                    process.restart()
                    homeScreen.value = makeTestScreen(events)
                }
                waitForIdle()
                then {
                    onNodeWithText(SCREEN_SAVED_TEXT).assertExists()
                    onNodeWithText(SCREEN_FIRST_SAVED_TEXT).assertExists()
                }
            }
        }
    }
    given(name = "News навигации открывает диалог, его результат получает Router") {
        val holder = makeTestHolder(makeTestScreen(events), navigationLogger)
        `when` {
            runComposeUiTest {
                setTestHost(holder, logger, isShown)
                onNodeWithText(SCREEN_OPEN_LABEL).performClick()
                waitForIdle()
                holder.execute(NavigationCommand.Pop(result = ScreenTestResult(count = SCREEN_RESULT_COUNT)))
                waitForIdle()
                isShown.value = false
                waitForIdle()
            }
            then {
                // Экран под диалогом виден: onHidden — только при снятии хоста. Результат Router переводит в
                // действие actions ViewModel экрана, а не в предупреждение по умолчанию.
                verifySequence {
                    events.onCreate(count = SCREEN_INITIAL_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onEvent(ScreenTestNews.Shown(count = SCREEN_RESULT_COUNT))
                    events.onHidden(VisibilityReason.Navigation)
                }
                confirmVerified(logger)
            }
        }
    }
    given(name = "результат полноэкранного экрана при возврате") {
        val holder = makeTestHolder(makeTestScreen(events), navigationLogger)
        `when` {
            runComposeUiTest {
                setTestHost(holder, logger, isShown)
                onNodeWithText(SCREEN_NEXT_LABEL).performClick()
                waitForIdle()
                holder.execute(NavigationCommand.Pop(result = ScreenTestResult(count = SCREEN_RESULT_COUNT)))
                waitForIdle()
                isShown.value = false
                waitForIdle()
            }
            then {
                // Результат ждал, пока экран скрыт: действие — только после второго onVisible.
                verifySequence {
                    events.onCreate(count = SCREEN_INITIAL_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onHidden(VisibilityReason.Navigation)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onEvent(ScreenTestNews.Shown(count = SCREEN_RESULT_COUNT))
                    events.onHidden(VisibilityReason.Navigation)
                }
                confirmVerified(logger)
            }
        }
    }
    given(name = "переход на другой экран и возврат назад") {
        val holder = makeTestHolder(makeTestScreen(events), navigationLogger)
        `when` {
            runComposeUiTest {
                setTestHost(holder, logger, isShown)
                holder.execute(NavigationCommand.Push(route = ScreenTestRoute.Next))
                waitForIdle()
                holder.back()
                waitForIdle()
                isShown.value = false
                waitForIdle()
            }
            then {
                verifySequence {
                    events.onCreate(count = SCREEN_INITIAL_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onHidden(VisibilityReason.Navigation)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onHidden(VisibilityReason.Navigation)
                }
                confirmVerified(logger)
            }
        }
    }
    given(name = "событие View, пока экран виден") {
        val holder = makeTestHolder(makeTestScreen(events), navigationLogger)
        `when` {
            runComposeUiTest {
                setTestHost(holder, logger, isShown)
                onNodeWithText(SCREEN_SHOW_LABEL).performClick()
                waitForIdle()
                isShown.value = false
                waitForIdle()
            }
            then {
                verifySequence {
                    events.onCreate(count = SCREEN_INITIAL_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onEvent(ScreenTestNews.Shown(count = SCREEN_INITIAL_COUNT))
                    events.onHidden(VisibilityReason.Navigation)
                }
            }
        }
    }
    given(name = "событие View, пришедшее при скрытом экране, показывается после возврата один раз") {
        val holder = makeTestHolder(makeHiddenNewsScreen(events), navigationLogger)
        `when` {
            runComposeUiTest {
                setTestHost(holder, logger, isShown)
                holder.execute(NavigationCommand.Push(route = ScreenTestRoute.Next))
                waitForIdle()
                holder.back()
                waitForIdle()
                isShown.value = false
                waitForIdle()
            }
            then {
                // Событие от второго скрытия (снятие хоста) View уже не видит: оно ждёт в очереди.
                verifySequence {
                    events.onCreate(count = SCREEN_INITIAL_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onHidden(VisibilityReason.Navigation)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onEvent(ScreenTestNews.Shown(count = SCREEN_INITIAL_COUNT))
                    events.onHidden(VisibilityReason.Navigation)
                }
            }
        }
    }
    given(name = "действие экрана без переходов меняет состояние") {
        val feature = ScreenTestFeature(initialCount = SCREEN_INITIAL_COUNT)
        val holder = makeNoNavigationHolder(
            NoNavigationScreen(feature, nextCount = SCREEN_RESULT_COUNT),
            navigationLogger,
        )
        `when` {
            runComposeUiTest {
                setTestHost(holder, logger, isShown)
                onNodeWithText(SCREEN_INITIAL_TEXT).performClick()
                waitForIdle()
                isShown.value = false
                waitForIdle()
            }
            then {
                feature.state
                    .value shouldBe SCREEN_RESULT_COUNT
                confirmVerified(logger)
            }
        }
    }
    given(name = "два экрана с разными ViewModel в одной записи") {
        val feature = ScreenTestFeature(initialCount = SCREEN_INITIAL_COUNT)
        val holder = makeTwoScreensHolder(
            NoNavigationScreen(feature, nextCount = SCREEN_RESULT_COUNT),
            makeTestScreen(events),
            navigationLogger,
        )
        `when` {
            runComposeUiTest {
                setTestHost(
                    holder,
                    logger,
                    isShown,
                )
                waitForIdle()
                isShown.value = false
                waitForIdle()
            }
            then {
                // Показ соседнего экрана не заменяет показ этого: видимость у каждой ViewModel своя.
                verifySequence {
                    events.onCreate(count = SCREEN_INITIAL_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onHidden(VisibilityReason.Navigation)
                }
            }
        }
    }
    given(name = "хранилище записи с фичами экрана") {
        val keysConsumer = mockk<(Set<String>) -> Unit>(relaxed = true)
        val holder = makeProbedTestHolder(makeTestScreen(events), keysConsumer, navigationLogger)
        `when` {
            runComposeUiTest {
                setTestHost(holder, logger, isShown)
                waitForIdle()
                isShown.value = false
                waitForIdle()
            }
            then {
                // Фича зарегистрирована в SavedStateHandle той записи, из чьего хранилища проба его прочитала.
                verifySequence { keysConsumer(setOf(SCREEN_FEATURE_KEY)) }
            }
        }
    }
})
