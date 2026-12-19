package io.github.nakulov.strata.screen.viewmodel

import androidx.lifecycle.SavedStateHandle
import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowExactlyTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
import io.github.nakulov.strata.screen.fixture.news.TestRouter
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class, StrataScreenHostApi::class)
class ViewStateOfSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // viewStateOf запускает сбор в viewModelScope в конструкторе: подмена Main — до создания ViewModel.
    Dispatchers.setMain(UnconfinedTestDispatcher())
    val containerScope = CoroutineScope(UnconfinedTestDispatcher())
    afterSpec {
        containerScope.cancel()
        Dispatchers.resetMain()
    }

    val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
    val router = TestRouter(mockk(), logger)
    val feature1 = ScreenTestFeature(initialCount = ARITY_VALUE_1)
    val feature2 = ScreenTestFeature(initialCount = ARITY_VALUE_2)
    val feature3 = ScreenTestFeature(initialCount = ARITY_VALUE_3)
    val feature4 = ScreenTestFeature(initialCount = ARITY_VALUE_4)
    val feature5 = ScreenTestFeature(initialCount = ARITY_VALUE_5)
    val feature6 = ScreenTestFeature(initialCount = ARITY_VALUE_6)
    val feature7 = ScreenTestFeature(initialCount = ARITY_VALUE_7)
    val feature8 = ScreenTestFeature(initialCount = ARITY_VALUE_8)
    val viewModel = ArityViewModel(
        registered = listOf(
            feature1,
            feature2,
            feature3,
            feature4,
            feature5,
            feature6,
            feature7,
            feature8,
        ),
        feature1 = feature1,
        feature2 = feature2,
        feature3 = feature3,
        feature4 = feature4,
        feature5 = feature5,
        feature6 = feature6,
        feature7 = feature7,
        feature8 = feature8,
    )

    withGivens(
        nameFn = { case -> "состояние ${case.arg1}" },
        case(arg1 = ArityViewState(values = ARITY_STATE_1), arg2 = viewModel.viewState),
        case(arg1 = ArityViewState(values = ARITY_STATE_2), arg2 = viewModel.two),
        case(arg1 = ArityViewState(values = ARITY_STATE_3), arg2 = viewModel.three),
        case(arg1 = ArityViewState(values = ARITY_STATE_4), arg2 = viewModel.four),
        case(arg1 = ArityViewState(values = ARITY_STATE_5), arg2 = viewModel.five),
        case(arg1 = ArityViewState(values = ARITY_STATE_6), arg2 = viewModel.six),
        case(arg1 = ArityViewState(values = ARITY_STATE_7), arg2 = viewModel.seven),
        case(arg1 = ArityViewState(values = ARITY_STATE_8), arg2 = viewModel.eight),
    ) { expected, viewState ->
        shouldReturnTest(expected) {
            viewState.value
        }
    }
    given(name = "изменилось состояние последней фичи") {
        `when` {
            viewModel.connect(
                handle = SavedStateHandle(),
                router = router,
                logger = logger,
            )
            feature8.accept(ScreenTestAction.Count(value = ARITY_CHANGED_VALUE))
            then {
                viewModel.eight
                    .value shouldBe ArityViewState(values = ARITY_CHANGED_STATE)
            }
        }
    }
    shouldThrowExactlyTest<IllegalArgumentException> {
        ArityViewModel(
            registered = listOf(
                feature1,
                feature2,
                feature3,
                feature4,
                feature5,
                feature6,
                feature7,
            ),
            feature1 = feature1,
            feature2 = feature2,
            feature3 = feature3,
            feature4 = feature4,
            feature5 = feature5,
            feature6 = feature6,
            feature7 = feature7,
            feature8 = feature8,
        )
    }
    withGivens(
        nameFn = { case -> "состояние экрана в контейнере: ${case.arg1}" },
        case(arg1 = "своя и общая фича", arg2 = listOf(feature1), arg3 = listOf(feature2)),
        case(arg1 = "только общие фичи", arg2 = emptyList(), arg3 = listOf(feature1, feature2)),
    ) { name, registered, shared ->
        shouldReturnTest(ArityViewState(values = ARITY_STATE_2), options = TestOptions(name)) {
            val step = SharedFeatureViewModel(
                registered = registered,
                shared = shared,
                feature1 = feature1,
                feature2 = feature2,
            )
            step.viewState
                .value
        }
    }
    given(name = "изменилось состояние общей фичи") {
        val step = SharedFeatureViewModel(
            registered = listOf(feature1),
            shared = listOf(feature2),
            feature1 = feature1,
            feature2 = feature2,
        )
        // Общую фичу запускает контейнер, а не экран.
        feature2.start(containerScope)
        `when` {
            feature2.accept(ScreenTestAction.Count(value = ARITY_CHANGED_VALUE))
            then {
                step.viewState
                    .value shouldBe ArityViewState(values = SHARED_CHANGED_STATE)
            }
        }
    }
    shouldThrowWithMessageTest<IllegalArgumentException>(message = SHARED_MISSING_FEATURE) {
        SharedFeatureViewModel(
            registered = listOf(feature1),
            shared = listOf(feature2),
            feature1 = feature1,
            feature2 = feature3,
        )
    }
})
