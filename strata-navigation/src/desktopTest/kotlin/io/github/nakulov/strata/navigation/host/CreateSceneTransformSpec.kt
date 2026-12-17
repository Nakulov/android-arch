package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import androidx.navigation3.scene.SceneStrategy
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.StrataNavigationTestApi
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.holder.createDetachedNavigationHolder
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk

@OptIn(ExperimentalTestApi::class, StrataNavigationTestApi::class)
class CreateSceneTransformSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение держателя роняет тест.
    val logger = mockk<StrataNavigationLogger>()
    val holder = createDetachedNavigationHolder(
        makeTransformScreens(),
        TestRoute.Feed,
        logger,
    )
    val strategies = mutableStateOf<List<SceneStrategy<Route>>>(listOf(PairSceneStrategy()))

    given(name = "стратегия показала ту же верхнюю запись иначе") {
        holder.execute(makeTransformOpenItem())
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder = holder, sceneStrategies = strategies.value) }
                waitForIdle()
                onNodeWithText(TRANSFORM_LIST).assertExists()
                mainClock.autoAdvance = false
                strategies.value = emptyList()
                mainClock.advanceTimeBy(TRANSFORM_START_MILLIS)
                then {
                    onNodeWithText(TRANSFORM_LIST).assertDoesNotExist()
                    onNodeWithText(TRANSFORM_ITEM).assertExists()
                }
            }
        }
    }

    given(name = "верхняя запись сменилась") {
        strategies.value = emptyList()
        `when` {
            runComposeUiTest {
                setContent { StrataNavHost(holder = holder, sceneStrategies = strategies.value) }
                waitForIdle()
                mainClock.autoAdvance = false
                holder.execute(makeTransformOpenItem())
                mainClock.advanceTimeBy(TRANSFORM_START_MILLIS)
                then {
                    onNodeWithText(TRANSFORM_LIST).assertExists()
                    onNodeWithText(TRANSFORM_ITEM).assertExists()
                }
            }
        }
    }
})
