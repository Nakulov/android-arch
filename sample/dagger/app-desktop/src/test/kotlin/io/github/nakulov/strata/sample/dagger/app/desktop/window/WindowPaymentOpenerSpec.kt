package io.github.nakulov.strata.sample.dagger.app.desktop.window

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.payment.createPaymentStartRoute
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence

class WindowPaymentOpenerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    given(name = "открыта оплата заказа 5") {
        val openWindows = mockk<OpenWindows> {
            justRun { open(any()) }
        }
        // Мок без заглушек: команда навигации уронила бы тест.
        val navigator = mockk<Navigator>()
        val opener = WindowPaymentOpener(openWindows)
        `when` {
            opener.open(navigator, orderId = 5)
            then {
                verifySequence {
                    openWindows.open(WindowContent.Payment(startRoute = createPaymentStartRoute(orderId = 5)))
                }
            }
        }
    }
})
