package io.github.nakulov.strata.sample.counter.main.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.FakeContractRoute
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.counter.api.CounterPickerContract
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.sample.counter.main.view.CounterActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.confirmVerified
import io.mockk.mockk
import io.mockk.verifySequence

class CounterRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val logger = mockk<StrataScreenLogger>(relaxUnitFun = true)
    val actions = mockk<CounterActions>(relaxUnitFun = true)
    val navigator = RecordingNavigator()
    val router = CounterRouter(
        navigator,
        logger,
        CounterPickerContract { input -> FakeContractRoute(input = input) },
    )

    given(name = "открыт выбор") {
        `when` {
            router.onNavigation(CounterNavigation.OpenPicker)
            then {
                navigator.commands shouldBe listOf(
                    NavigationCommand.Push(route = FakeContractRoute(input = Unit)),
                )
            }
        }
    }

    given(name = "выбрано число") {
        `when` {
            router.onResult(CounterPickerResult(id = 42L), actions)
            then {
                verifySequence { actions.applyPicked(id = 42L) }
            }
        }
    }

    given(name = "результат чужого экрана") {
        `when` {
            router.onResult(CounterForeignResult, actions)
            then {
                verifySequence { logger.warn(message = COUNTER_UNHANDLED_MESSAGE) }
                confirmVerified(actions)
            }
        }
    }
})
