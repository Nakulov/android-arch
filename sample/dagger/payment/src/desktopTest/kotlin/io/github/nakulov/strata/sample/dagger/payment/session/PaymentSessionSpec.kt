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

private const val ORDER_ID = 5L

class PaymentSessionSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val sessionId = 7L
    val closeAction = slot<() -> Unit>()
    val lifecycle = mockk<StackLifecycle> {
        justRun { onClose(capture(closeAction)) }
    }
    val gateway = mockk<PaymentGateway> {
        every { createSession() } returns sessionId
        justRun { pay(any(), any()) }
        justRun { closeSession(any()) }
    }
    val session = PaymentSession(gateway, lifecycle)

    given(name = "заказ оплачен") {
        `when` {
            session.pay(ORDER_ID)
            then {
                verifySequence {
                    gateway.createSession()
                    gateway.pay(sessionId, ORDER_ID)
                }
            }
        }
    }

    given(name = "стек закрыт") {
        `when` {
            closeAction.captured()
            then {
                verifySequence {
                    gateway.createSession()
                    gateway.closeSession(sessionId)
                }
            }
        }
    }
})
