package io.github.nakulov.strata.sample.dagger.payment

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.test.RecordingNavigator
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentRoute
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class ActivityPaymentModuleSpec : BehaviorSpec({
    given(name = "открыта оплата заказа 5") {
        val navigator = RecordingNavigator()
        val opener = ActivityPaymentModule.providePaymentOpener()
        `when` {
            opener.open(navigator, orderId = 5)
            then {
                navigator.commands shouldBe listOf(NavigationCommand.Push(route = PaymentRoute(orderId = 5)))
            }
        }
    }
})
