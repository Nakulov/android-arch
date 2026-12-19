package io.github.nakulov.strata.sample.payment.main.router

import android.content.Intent
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.verifySequence

class PaymentRouterSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val closer = mockk<ActivityCloser>(relaxUnitFun = true)
    val router = PaymentRouter(closer, logger)

    given(name = "заказ оплачен") {
        val paidIntent = mockk<Intent>()
        // Конструктор Intent в host-тесте падает: подменяется формат, который его вызывает.
        mockkObject(PaymentIntentFormat) {
            every { PaymentIntentFormat.createPaidIntent(orderId = 7L) } returns paidIntent
            `when` {
                router.onNavigation(PaymentNavigation.Paid(orderId = 7L))
                then {
                    verifySequence { closer.close(paidIntent) }
                }
            }
        }
    }

    given(name = "оплата отменена") {
        `when` {
            router.onNavigation(PaymentNavigation.Cancelled)
            then {
                verifySequence { closer.close() }
            }
        }
    }
})
