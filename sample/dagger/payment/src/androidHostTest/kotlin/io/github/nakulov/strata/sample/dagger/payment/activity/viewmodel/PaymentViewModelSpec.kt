package io.github.nakulov.strata.sample.dagger.payment.activity.viewmodel

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.PaymentActor
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.PaymentFeature
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.model.PaymentParams
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentRouter
import io.github.nakulov.strata.sample.dagger.payment.activity.view.model.PaymentViewState
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.test.runScreenTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.mockk
import io.mockk.verifySequence

class PaymentViewModelSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    // Мок без заглушек: предупреждение экрана роняет тест.
    val logger = mockk<StrataScreenLogger>()
    val closer = mockk<ActivityCloser>(relaxUnitFun = true)
    val router = PaymentRouter(closer, logger)

    // Весь путь панели: действие → фича → Router → закрытие Activity.
    given(name = "касса заказа 5 открыта, нажато «Закрыть»") {
        `when` {
            val snapshot = runScreenTest(
                router = router,
                logger = logger,
                viewModelSupplier = {
                    PaymentViewModel(PaymentFeature(PaymentActor()), PaymentParams(orderId = 5))
                },
            ) {
                create()
                viewModel.actions
                    .close()
            }
            then {
                snapshot.viewState shouldBe PaymentViewState(orderId = 5)
                verifySequence { closer.close() }
            }
        }
    }
})
