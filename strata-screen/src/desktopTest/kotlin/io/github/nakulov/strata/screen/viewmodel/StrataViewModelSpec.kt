package io.github.nakulov.strata.screen.viewmodel

import androidx.lifecycle.SavedStateHandle
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestSaver
import io.github.nakulov.strata.screen.fixture.viewmodel.ScreenTestEvents
import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewModel
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class, StrataScreenHostApi::class)
class StrataViewModelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // viewModelScope работает на Dispatchers.Main: подмена — до создания ViewModel в теле спеки.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    afterSpec { Dispatchers.resetMain() }

    val events = mockk<ScreenTestEvents>(relaxUnitFun = true)
    val feature = ScreenTestFeature(initialCount = VIEW_MODEL_INITIAL_COUNT, saver = ScreenTestSaver())
    val viewModel = TestViewModel(feature, events)

    given(name = "подключение после убийства процесса") {
        val sourceHandle = SavedStateHandle()
        val sourceEvents = mockk<ScreenTestEvents>(relaxUnitFun = true)
        val source = TestViewModel(
            ScreenTestFeature(initialCount = VIEW_MODEL_SAVED_COUNT, saver = ScreenTestSaver()),
            sourceEvents,
        )
        source.connect(handle = sourceHandle)
        `when` {
            val restoredHandle = SavedStateHandle.createHandle(
                restoredState = sourceHandle.savedStateProvider()
                    .saveState(),
                defaultState = null,
            )
            viewModel.connect(handle = restoredHandle)
            then {
                verifySequence { events.onCreate(count = VIEW_MODEL_SAVED_COUNT) }
            }
        }
    }
    given(name = "повторное подключение") {
        `when` {
            viewModel.connect(handle = SavedStateHandle())
            viewModel.connect(handle = SavedStateHandle())
            then {
                verifySequence { events.onCreate(count = VIEW_MODEL_INITIAL_COUNT) }
            }
        }
    }
    given(name = "фича запущена при подключении") {
        `when` {
            viewModel.connect(handle = SavedStateHandle())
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
})
