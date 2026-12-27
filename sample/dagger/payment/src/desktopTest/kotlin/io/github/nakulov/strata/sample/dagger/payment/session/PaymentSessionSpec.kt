package io.github.nakulov.strata.sample.dagger.payment.session

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verifySequence

class PaymentSessionSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val sessionId = 7L
    val closeAction = slot<() -> Unit>()
    val lifecycle = mockk<StackLifecycle> {
        justRun { onClose(capture(closeAction)) }
    }
    val gateway = mockk<PaymentGateway> {
        every { openSession() } returns sessionId
        justRun { pay(any(), any()) }
        justRun { closeSession(any()) }
    }
    val session = PaymentSession(gateway, lifecycle)

    given(name = "заказ оплачен") {
        `when` {
            session.pay(orderId = 5)
            then {
                verifySequence {
                    gateway.openSession()
                    gateway.pay(sessionId, orderId = 5)
                }
            }
        }
    }

    given(name = "стек закрыт") {
        `when` {
            closeAction.captured()
            then {
                verifySequence {
                    gateway.openSession()
                    gateway.closeSession(sessionId)
                }
            }
        }
    }
})
