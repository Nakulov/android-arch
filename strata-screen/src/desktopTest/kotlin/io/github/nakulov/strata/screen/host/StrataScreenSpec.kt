package io.github.nakulov.strata.screen.host

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.StrataNavigationLogger
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.news.ScreenTestResult
import io.github.nakulov.strata.screen.fixture.view.SCREEN_OPEN_LABEL
import io.github.nakulov.strata.screen.fixture.view.SCREEN_SHOW_LABEL
import io.github.nakulov.strata.screen.fixture.view.ScreenTestRoute
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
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
        val holder = testNavigationHolder(
            makeScreenTestScreens(makeTestScreen(events)),
            ScreenTestRoute.Home,
            navigationLogger,
        )
        `when` {
            runComposeUiTest {
                setContent {
                    TestHost(
                        holder = holder,
                        logger = logger,
                        isShown = isShown.value,
                    )
                }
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
    given(name = "News навигации открывает диалог, его результат получает Router") {
        val holder = testNavigationHolder(
            makeScreenTestScreens(makeTestScreen(events)),
            ScreenTestRoute.Home,
            navigationLogger,
        )
        `when` {
            runComposeUiTest {
                setContent {
                    TestHost(
                        holder = holder,
                        logger = logger,
                        isShown = isShown.value,
                    )
                }
                onNodeWithText(SCREEN_OPEN_LABEL).performClick()
                waitForIdle()
                holder.execute(NavigationCommand.Pop(result = ScreenTestResult(count = SCREEN_RESULT_COUNT)))
                waitForIdle()
                isShown.value = false
                waitForIdle()
            }
            then {
                // Экран под диалогом виден: onHidden — только при снятии хоста.
                verifySequence {
                    events.onCreate(count = SCREEN_INITIAL_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onHidden(VisibilityReason.Navigation)
                }
                verifySequence { logger.warn(SCREEN_UNHANDLED_RESULT) }
            }
        }
    }
    given(name = "результат полноэкранного экрана при возврате") {
        val holder = testNavigationHolder(
            makeScreenTestScreens(makeTestScreen(events)),
            ScreenTestRoute.Home,
            navigationLogger,
        )
        `when` {
            runComposeUiTest {
                setContent {
                    TestHost(
                        holder = holder,
                        logger = logger,
                        isShown = isShown.value,
                    )
                }
                holder.execute(NavigationCommand.Push(route = ScreenTestRoute.Next))
                waitForIdle()
                holder.execute(NavigationCommand.Pop(result = ScreenTestResult(count = SCREEN_RESULT_COUNT)))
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
                verifySequence { logger.warn(SCREEN_UNHANDLED_RESULT) }
            }
        }
    }
    given(name = "переход на другой экран и возврат назад") {
        val holder = testNavigationHolder(
            makeScreenTestScreens(makeTestScreen(events)),
            ScreenTestRoute.Home,
            navigationLogger,
        )
        `when` {
            runComposeUiTest {
                setContent {
                    TestHost(
                        holder = holder,
                        logger = logger,
                        isShown = isShown.value,
                    )
                }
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
        val holder = testNavigationHolder(
            makeScreenTestScreens(makeTestScreen(events)),
            ScreenTestRoute.Home,
            navigationLogger,
        )
        `when` {
            runComposeUiTest {
                setContent {
                    TestHost(
                        holder = holder,
                        logger = logger,
                        isShown = isShown.value,
                    )
                }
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
        val holder = testNavigationHolder(
            makeScreenTestScreens(makeHiddenNewsScreen(events)),
            ScreenTestRoute.Home,
            navigationLogger,
        )
        `when` {
            runComposeUiTest {
                setContent {
                    TestHost(
                        holder = holder,
                        logger = logger,
                        isShown = isShown.value,
                    )
                }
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
})
