package io.github.nakulov.strata.sample.home

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.navigation.test.testNavigationHolder
import io.github.nakulov.strata.sample.home.main.router.HomeRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class HomeScreensSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Main нужен StrataView и viewModelScope; на десктопе его нет — подмена до теста.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    // Мок без заглушек: предупреждение держателя роняет тест.
    val holder = testNavigationHolder(
        makeHomeTestScreens(),
        HomeRoute,
        mockk<StrataNavigationLogger>(),
    )

    given(name = "главный экран открыт") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                waitForIdle()
                then {
                    onNodeWithText(HOME_TITLE_TEXT).assertExists()
                    onNodeWithText(FIRST_ITEM_TEXT).assertExists()
                    onNodeWithText(SECOND_ITEM_TEXT).assertExists()
                }
            }
        }
    }

    given(name = "нажат второй пункт") {
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder) }
                onNodeWithText(SECOND_ITEM_TEXT).performClick()
                waitForIdle()
                then {
                    onNodeWithText(SECOND_SCREEN_TEXT).assertExists()
                    onNodeWithText(HOME_TITLE_TEXT).assertDoesNotExist()
                }
            }
        }
    }

    shouldThrowWithMessageTest<IllegalArgumentException>(message = REPEATED_IDS_MESSAGE) {
        createHomeScreens(makeRepeatedItems())
    }
})
