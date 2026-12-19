package io.github.nakulov.strata.sample.counter.picker.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.counter.api.model.CounterPickerResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class CounterPickerRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val navigator = RecordingNavigator()
    val router = CounterPickerRouter(navigator, logger)

    given(name = "число выбрано") {
        `when` {
            router.onNavigation(CounterPickerNavigation.Picked(id = 7L))
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Pop(result = CounterPickerResult(id = 7L)))
            }
        }
    }
})
