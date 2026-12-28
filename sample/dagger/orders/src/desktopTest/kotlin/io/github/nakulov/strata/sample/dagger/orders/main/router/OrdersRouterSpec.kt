package io.github.nakulov.strata.sample.dagger.orders.main.router

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.payment.api.PaymentOpener
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

class OrdersRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val navigator = mockk<Navigator>()
    val opener = mockk<PaymentOpener> {
        justRun { open(any(), any()) }
    }
    val router = OrdersRouter(
        navigator,
        opener,
        mockk<StrataScreenLogger>(),
    )

    given(name = "нажата оплата заказа 5") {
        `when` {
            router.onNavigation(OrdersNavigation.OpenPayment(orderId = 5))
            then {
                verifySequence { opener.open(navigator, orderId = 5) }
            }
        }
    }
})
