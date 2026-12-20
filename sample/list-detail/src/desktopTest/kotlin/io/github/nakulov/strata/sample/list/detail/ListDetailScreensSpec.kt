package io.github.nakulov.strata.sample.list.detail

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runSkikoComposeUiTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.adaptive.scene.rememberListDetailStrategy
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.host.rememberNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.material3.scene.rememberBottomSheetStrategy
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.test.process.TestProcess
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class ListDetailScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = testNavigationHolder(
        Screens(createListDetailScreens()),
        ListDetailRoute,
        logger,
    )

    given(name = "широкое окно: второй элемент вместо первого") {
        `when` {
            runSkikoComposeUiTest(size = makeWideWindow()) {
                setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy())) }
                onNodeWithText(EMPTY_TEXT).assertExists()
                onNodeWithText(OPEN_FIRST_TEXT).performClick()
                onNodeWithText(OPEN_SECOND_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SECOND_ITEM_TEXT).assertExists()
                    onNodeWithText(FIRST_ITEM_TEXT).assertDoesNotExist()
                    onNodeWithText(OPEN_SECOND_TEXT).assertIsSelected()
                    onNodeWithText(OPEN_FIRST_TEXT).assertIsNotSelected()
                    onNodeWithText(SECOND_TAB_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "широкое окно: тап по уже открытому элементу") {
        `when` {
            runSkikoComposeUiTest(size = makeWideWindow()) {
                setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy())) }
                onNodeWithText(OPEN_FIRST_TEXT).performClick()
                onNodeWithText(INCREMENT_TEXT).performClick()
                onNodeWithText(OPEN_FIRST_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(COUNT_ONE_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "широкое окно: настройки поверх элемента и обратно") {
        `when` {
            runSkikoComposeUiTest(size = makeWideWindow()) {
                setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy())) }
                onNodeWithText(OPEN_FIRST_TEXT).performClick()
                onNodeWithText(OPEN_SETTINGS_TEXT).performClick()
                waitForIdle()
                onNodeWithText(SETTINGS_TEXT).assertExists()
                onNodeWithText(OPEN_FIRST_TEXT).assertIsSelected()
                onNodeWithText(CLOSE_SETTINGS_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SETTINGS_TEXT).assertDoesNotExist()
                    onNodeWithText(FIRST_ITEM_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "широкое окно: фильтр поверх элемента, результат — списку") {
        `when` {
            runSkikoComposeUiTest(size = makeWideWindow()) {
                setContent {
                    StrataNavHost(
                        holder,
                        sceneStrategies = listOf(rememberListDetailStrategy(), rememberBottomSheetStrategy()),
                    )
                }
                onNodeWithText(OPEN_FIRST_TEXT).performClick()
                onNodeWithText(OPEN_FILTER_TEXT).performClick()
                waitForIdle()
                onNodeWithText(FIRST_ITEM_TEXT).assertExists()
                onNodeWithText(EVEN_FILTER_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(EVEN_FILTER_SELECTED_TEXT).assertExists()
                    onNodeWithText(EVEN_FILTER_TEXT).assertDoesNotExist()
                    onNodeWithText(FIRST_ITEM_TEXT).assertExists()
                    onNodeWithText(OPEN_FIRST_TEXT).assertIsSelected()
                }
            }
        }
    }

    given(name = "широкое окно: фильтр закрыт без выбора, список остаётся с прежним фильтром") {
        `when` {
            runSkikoComposeUiTest(size = makeWideWindow()) {
                setContent {
                    StrataNavHost(
                        holder,
                        sceneStrategies = listOf(rememberListDetailStrategy(), rememberBottomSheetStrategy()),
                    )
                }
                onNodeWithText(OPEN_FIRST_TEXT).performClick()
                onNodeWithText(OPEN_FILTER_TEXT).performClick()
                waitForIdle()
                onNodeWithText(EVEN_FILTER_TEXT).assertExists()
                runOnIdle { holder.back() }
                waitForIdle()
                then {
                    onNodeWithText(ALL_FILTER_SELECTED_TEXT).assertExists()
                    onNodeWithText(EVEN_FILTER_TEXT).assertDoesNotExist()
                    onNodeWithText(OPEN_FIRST_TEXT).assertIsSelected()
                }
            }
        }
    }

    given(name = "широкое окно: вторая вкладка") {
        `when` {
            runSkikoComposeUiTest(size = makeWideWindow()) {
                setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy())) }
                onNodeWithText(SECOND_TAB_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SECOND_LIST_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "широкое окно: «назад» с элемента") {
        `when` {
            runSkikoComposeUiTest(size = makeWideWindow()) {
                setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy())) }
                onNodeWithText(OPEN_FIRST_TEXT).performClick()
                runOnIdle { holder.back() }
                waitForIdle()
                then {
                    onNodeWithText(EMPTY_TEXT).assertExists()
                    onNodeWithText(FIRST_ITEM_TEXT).assertDoesNotExist()
                    onNodeWithText(OPEN_FIRST_TEXT).assertIsNotSelected()
                }
            }
        }
    }

    given(name = "широкое окно: счёт элемента и фильтр, затем процесс убит и восстановлен") {
        val process = TestProcess()
        `when` {
            runSkikoComposeUiTest(size = makeWideWindow()) {
                setContent {
                    process.Content {
                        StrataNavHost(
                            rememberNavigationHolder(
                                Screens(createListDetailScreens()),
                                ListDetailRoute,
                                logger,
                            ),
                            sceneStrategies = listOf(rememberListDetailStrategy(), rememberBottomSheetStrategy()),
                        )
                    }
                }
                onNodeWithText(OPEN_FIRST_TEXT).performClick()
                onNodeWithText(INCREMENT_TEXT).performClick()
                onNodeWithText(OPEN_FILTER_TEXT).performClick()
                waitForIdle()
                onNodeWithText(EVEN_FILTER_TEXT).performClick()
                waitForIdle()
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(FIRST_ITEM_TEXT).assertExists()
                    onNodeWithText(COUNT_ONE_TEXT).assertExists()
                    onNodeWithText(EVEN_FILTER_SELECTED_TEXT).assertExists()
                    onNodeWithText(OPEN_FIRST_TEXT).assertIsSelected()
                }
            }
        }
    }

    given(name = "широкое окно: вторая вкладка, затем процесс убит и восстановлен") {
        val process = TestProcess()
        `when` {
            runSkikoComposeUiTest(size = makeWideWindow()) {
                setContent {
                    process.Content {
                        StrataNavHost(
                            rememberNavigationHolder(
                                Screens(createListDetailScreens()),
                                ListDetailRoute,
                                logger,
                            ),
                            sceneStrategies = listOf(rememberListDetailStrategy()),
                        )
                    }
                }
                onNodeWithText(SECOND_TAB_TEXT).performClick()
                waitForIdle()
                runOnIdle { process.restart() }
                waitForIdle()
                then {
                    onNodeWithText(SECOND_LIST_TEXT).assertExists()
                    onNodeWithText(SECOND_TAB_TEXT).assertIsSelected()
                }
            }
        }
    }

    given(name = "узкое окно: «назад» с элемента возвращает список и панель") {
        `when` {
            runSkikoComposeUiTest(size = makeNarrowWindow()) {
                setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy())) }
                onNodeWithText(OPEN_FIRST_TEXT).performClick()
                waitForIdle()
                runOnIdle { holder.back() }
                waitForIdle()
                then {
                    onNodeWithText(OPEN_FIRST_TEXT).assertExists()
                    onNodeWithText(SECOND_TAB_TEXT).assertExists()
                    onNodeWithText(FIRST_ITEM_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    given(name = "узкое окно: элемент на всё окно, панели вкладок нет") {
        `when` {
            runSkikoComposeUiTest(size = makeNarrowWindow()) {
                setContent { StrataNavHost(holder, sceneStrategies = listOf(rememberListDetailStrategy())) }
                onNodeWithText(SECOND_TAB_TEXT).assertExists()
                onNodeWithText(OPEN_FIRST_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(FIRST_ITEM_TEXT).assertExists()
                    onNodeWithText(OPEN_FIRST_TEXT).assertDoesNotExist()
                    onNodeWithText(SECOND_TAB_TEXT).assertDoesNotExist()
                }
            }
        }
    }
})
