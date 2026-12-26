package io.github.nakulov.strata.screen.host

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.test.process.TestProcess
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.news.ScreenTestResult
import io.github.nakulov.strata.screen.fixture.view.CONTAINER_SELECT_LABEL
import io.github.nakulov.strata.screen.fixture.view.SCREEN_OPEN_LABEL
import io.github.nakulov.strata.screen.fixture.view.SCREEN_SHOW_LABEL
import io.github.nakulov.strata.screen.fixture.view.ScreenTestRoute
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class StrataContainerScreenSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataContainerView и viewModelScope; на десктопе его нет — подмена до теста, как в StrataScreenSpec.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val events = mockk<ScreenTestEvents>(relaxUnitFun = true)
    val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
    // Мок без заглушек: предупреждение держателя роняет тест.
    val navigationLogger = mockk<StrataNavigationLogger>()
    val isShown = mutableStateOf(value = true)

    given(name = "вкладку сменили News фичи") {
        val holder = makeContainerHolder(events, navigationLogger)
        `when` {
            runComposeUiTest {
                setTestHost(holder, logger, isShown)
                onNodeWithText(CONTAINER_HOME_SHOWN).assertExists()
                onNodeWithText(CONTAINER_SELECT_LABEL).performClick()
                waitForIdle()
                then {
                    onNodeWithText(CONTAINER_SECOND_SHOWN).assertExists()
                    onNodeWithText(CONTAINER_HOME_SHOWN).assertDoesNotExist()
                    onNodeWithText(CONTAINER_SECOND_TITLE).assertExists()
                }
            }
        }
    }

    given(name = "вкладку сменили мимо фичи, затем пришло событие View") {
        val holder = makeContainerHolder(events, navigationLogger)
        `when` {
            runComposeUiTest {
                setTestHost(holder, logger, isShown)
                waitForIdle()
                holder.execute(NavigationCommand.SelectStack(stack = ScreenTestRoute.SecondTab))
                waitForIdle()
                onNodeWithText(CONTAINER_SECOND_SHOWN).assertExists()
                onNodeWithText(SCREEN_SHOW_LABEL).performClick()
                waitForIdle()
                isShown.value = false
                waitForIdle()
            }
            then {
                // onCreate один: смена вкладки ViewModel контейнера не пересоздаёт. onHidden один — снятие хоста:
                // при смене вкладки контейнер остаётся на экране.
                verifySequence {
                    events.onCreate(count = CONTAINER_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onEvent(ScreenTestNews.Shown(count = CONTAINER_COUNT))
                    events.onHidden(VisibilityReason.Navigation)
                }
            }
        }
    }

    given(name = "экран внутри вкладки открыт и закрыт") {
        val holder = makeContainerHolder(events, navigationLogger)
        `when` {
            runComposeUiTest {
                setTestHost(
                    holder,
                    logger,
                    isShown,
                )
                waitForIdle()
                holder.execute(NavigationCommand.OnChild(NavigationCommand.Push(route = ScreenTestRoute.Next)))
                waitForIdle()
                onNodeWithText(CONTAINER_NEXT_TITLE).assertExists()
                onNodeWithText(CONTAINER_HOME_SHOWN).assertExists()
                holder.back()
                waitForIdle()
                onNodeWithText(CONTAINER_NEXT_TITLE).assertDoesNotExist()
                isShown.value = false
                waitForIdle()
            }
            then {
                // Контейнер на экране всё время: onHidden — только снятие хоста.
                verifySequence {
                    events.onCreate(count = CONTAINER_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onHidden(VisibilityReason.Navigation)
                }
            }
        }
    }

    given(name = "приложение свёрнуто и развёрнуто") {
        val hostOwner = mockk<LifecycleOwner>()
        val hostLifecycle = LifecycleRegistry.createUnsafe(hostOwner)
        every { hostOwner.lifecycle } returns hostLifecycle
        hostLifecycle.currentState = Lifecycle.State.RESUMED
        val holder = makeContainerHolder(events, navigationLogger)
        `when` {
            runComposeUiTest {
                setContent {
                    CompositionLocalProvider(LocalLifecycleOwner provides hostOwner) {
                        TestHost(
                            holder = holder,
                            logger = logger,
                            isShown = isShown.value,
                        )
                    }
                }
                waitForIdle()
                runOnIdle { hostLifecycle.currentState = Lifecycle.State.CREATED }
                waitForIdle()
                runOnIdle { hostLifecycle.currentState = Lifecycle.State.RESUMED }
                waitForIdle()
                isShown.value = false
                waitForIdle()
            }
            then {
                // Причину скрытия хост передаёт ViewModel как есть: уход приложения в фон — не навигация.
                verifySequence {
                    events.onCreate(count = CONTAINER_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onHidden(VisibilityReason.AppForeground)
                    events.onVisible(VisibilityReason.AppForeground)
                    events.onHidden(VisibilityReason.Navigation)
                }
            }
        }
    }

    given(name = "диалог над контейнером закрыт с результатом") {
        val holder = makeContainerHolder(events, navigationLogger)
        `when` {
            runComposeUiTest {
                setTestHost(holder, logger, isShown)
                waitForIdle()
                onNodeWithText(SCREEN_OPEN_LABEL).performClick()
                waitForIdle()
                holder.execute(NavigationCommand.Pop(result = ScreenTestResult(count = CONTAINER_RESULT_COUNT)))
                waitForIdle()
                isShown.value = false
                waitForIdle()
            }
            then {
                // Последний onHidden — снятие хоста, как в StrataScreenSpec.
                verifySequence {
                    events.onCreate(count = CONTAINER_COUNT)
                    events.onVisible(VisibilityReason.Navigation)
                    events.onEvent(ScreenTestNews.Shown(count = CONTAINER_RESULT_COUNT))
                    events.onHidden(VisibilityReason.Navigation)
                }
            }
        }
    }

    given(name = "вложенный экран над панелью берёт ViewModel контейнера") {
        val containerScreen = mutableStateOf(makeTestContainerScreen(events))
        val holder = makeSharedContainerHolder(containerScreen, navigationLogger)
        `when` {
            runComposeUiTest {
                setTestHost(holder, logger, isShown)
                waitForIdle()
                then {
                    onNodeWithText(CONTAINER_COUNT_SHOWN).assertExists()
                }
            }
        }
    }

    given(name = "состояние фичи контейнера после убийства процесса") {
        val containerScreen = mutableStateOf(makeSavedContainerScreen(events))
        val holder = makeSharedContainerHolder(containerScreen, navigationLogger)
        val process = TestProcess()
        `when` {
            runComposeUiTest {
                setContent {
                    process.Content {
                        TestHost(
                            holder,
                            logger,
                            isShown = true,
                        )
                    }
                }
                runOnIdle {
                    process.restart()
                    containerScreen.value = makeTestContainerScreen(events)
                }
                waitForIdle()
                then {
                    onNodeWithText(CONTAINER_SAVED_COUNT_SHOWN).assertExists()
                }
            }
        }
    }
})
