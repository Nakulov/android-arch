package io.github.nakulov.strata.sample.picker.main.feature.picker

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.picker.main.feature.picker.model.PickerAction
import io.github.nakulov.strata.sample.picker.main.feature.picker.model.PickerState
import io.github.nakulov.strata.sample.picker.main.router.PickerNavigation
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

private const val RED_COLOR = "красный"
private const val GREEN_COLOR = "зелёный"

@OptIn(ExperimentalCoroutinesApi::class)
class PickerFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<PickerNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = PickerFeature(selected = RED_COLOR)

    withGivens(
        nameFn = { case -> "начальное состояние, текущий цвет: ${case.arg1}" },
        case(
            arg1 = RED_COLOR,
            arg2 = PickerState(colors = listOf(RED_COLOR, GREEN_COLOR), selected = RED_COLOR),
        ),
        case(
            arg1 = null,
            arg2 = PickerState(colors = listOf(RED_COLOR, GREEN_COLOR), selected = null),
        ),
    ) { selected, expected ->
        shouldReturnTest(expected) {
            PickerFeature(selected).state.value
        }
    }

    withGivens(
        nameFn = { case -> "действие: ${case.arg1}" },
        case(arg1 = PickerAction.Pick(color = GREEN_COLOR), arg2 = PickerNavigation.Picked(color = GREEN_COLOR)),
        case(arg1 = PickerAction.Clear, arg2 = PickerNavigation.Cleared),
    ) { action, navigation ->
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(action)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(navigation)) }
            }
        }
    }
})
