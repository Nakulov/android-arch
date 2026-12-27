package io.github.nakulov.strata.sample.dagger.payment.confirm.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class ConfirmRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = RecordingNavigator()
    val router = ConfirmRouter(navigator, mockk<StrataScreenLogger>())

    given(name = "экран закрыт") {
        `when` {
            router.onNavigation(ConfirmNavigation.Closed)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Pop())
            }
        }
    }
})
