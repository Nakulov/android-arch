package io.github.nakulov.strata.sample.payment.main.viewmodel

import android.content.Intent
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.sample.payment.main.feature.payment.PaymentFeature
import io.github.nakulov.strata.sample.payment.main.router.PaymentIntentFormat
import io.github.nakulov.strata.sample.payment.main.router.PaymentRouter
import io.github.nakulov.strata.sample.payment.main.view.model.PaymentViewState
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.test.runScreenTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.verifySequence

class PaymentViewModelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val closer = mockk<ActivityCloser>(relaxUnitFun = true)
    val router = PaymentRouter(closer, logger)

    given(name = "экран открыт с заказом") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { PaymentViewModel(PaymentFeature(orderId = 7L)) },
            ) {
                create()
            }
            then {
                snapshot.viewState shouldBe PaymentViewState(orderId = 7L)
            }
        }
    }

    given(name = "View берёт действия у модели") {
        `when` {
            var same = false
            runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { PaymentViewModel(PaymentFeature(orderId = 7L)) },
            ) {
                create()
                same = viewModel.actions === viewModel
            }
            then {
                same shouldBe true
            }
        }
    }

    given(name = "нажато «Оплатить»") {
        val paidIntent = mockk<Intent>()
        // Конструктор Intent в host-тесте падает: подменяется формат, который его вызывает.
        mockkObject(PaymentIntentFormat) {
            every { PaymentIntentFormat.createPaidIntent(orderId = 7L) } returns paidIntent
            `when` {
                runScreenTest(
                    router = router,
                    logger = logger,
                    viewModelSupplier = { PaymentViewModel(PaymentFeature(orderId = 7L)) },
                ) {
                    create()
                    viewModel.pay()
                }
                then {
                    verifySequence { closer.close(paidIntent) }
                }
            }
        }
    }

    given(name = "нажато «Отменить»") {
        `when` {
            runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = { PaymentViewModel(PaymentFeature(orderId = 7L)) },
            ) {
                create()
                viewModel.cancel()
            }
            then {
                verifySequence { closer.close() }
            }
        }
    }
})
