package io.github.nakulov.strata.sample.counter.main.viewmodel

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.test.FakeContractRoute
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.counter.api.CounterPickerContract
import io.github.nakulov.strata.sample.counter.main.feature.counter.CREATED_ENTRY
import io.github.nakulov.strata.sample.counter.main.feature.counter.CounterFeature
import io.github.nakulov.strata.sample.counter.main.router.CounterRouter
import io.github.nakulov.strata.sample.counter.main.view.model.CounterEvent
import io.github.nakulov.strata.sample.counter.main.view.model.CounterViewState
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.test.ScreenSnapshot
import io.github.nakulov.strata.screen.test.runScreenTest
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class CounterViewModelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val router = CounterRouter(
        RecordingNavigator(),
        logger,
        CounterPickerContract { input -> FakeContractRoute(input = input) },
    )

    given(name = "плюс один и показ счёта") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { CounterViewModel(CounterFeature()) },
            ) {
                create()
                viewModel.increment()
                viewModel.save()
            }
            then {
                snapshot shouldBe ScreenSnapshot(
                    viewState = CounterViewState(count = 1, visibilityLog = listOf(CREATED_ENTRY)),
                    events = listOf(CounterEvent.Saved(count = 1)),
                )
            }
        }
    }

    given(name = "экран показан и скрыт") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { CounterViewModel(CounterFeature()) },
            ) {
                create()
                visible()
                hidden(VisibilityReason.AppForeground)
            }
            then {
                snapshot.viewState shouldBe CounterViewState(
                    count = 0,
                    visibilityLog = listOf(
                        CREATED_ENTRY,
                        "onVisible(Navigation)",
                        "onHidden(AppForeground)",
                    ),
                )
            }
        }
    }

    given(name = "убийство процесса после выбора числа") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { CounterViewModel(CounterFeature()) },
            ) {
                create()
                viewModel.applyPicked(id = 42L)
                saveAndRecreate()
            }
            then {
                // Журнал начинается заново: сохраняется только счёт.
                snapshot.viewState shouldBe CounterViewState(count = 42, visibilityLog = listOf(CREATED_ENTRY))
            }
        }
    }
})
