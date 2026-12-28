package io.github.nakulov.strata.sample.dagger.payment.main.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk

class UnpaidRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = RecordingNavigator()
    val router = UnpaidRouter(navigator, mockk<StrataScreenLogger>())

    given(name = "выбран заказ 5") {
        `when` {
            router.onNavigation(UnpaidNavigation.OpenConfirm(orderId = 5))
            then {
                val route = ConfirmRoute(orderId = 5, isOpenedFromList = true)
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = route))
            }
        }
    }
})
