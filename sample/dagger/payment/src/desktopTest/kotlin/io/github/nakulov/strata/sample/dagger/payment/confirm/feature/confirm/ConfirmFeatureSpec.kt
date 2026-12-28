package io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmAction
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmParams
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmState
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmNavigation
import io.github.nakulov.strata.sample.dagger.payment.session.PaymentSession
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class ConfirmFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<ConfirmNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val storage = mockk<OrderStorage> {
        every { observeOrders() } returns flowOf(listOf(makePaidMugOrder(), makeKettleOrder()))
        justRun { markPaid(any()) }
    }
    val session = mockk<PaymentSession> {
        justRun { pay(any()) }
    }
    val actor = ConfirmActor(
        ConfirmParams(orderId = KETTLE_ORDER_ID, isOpenedFromList = true),
        storage,
        session,
    )
    val feature = ConfirmFeature(actor)

    withGivens(
        nameFn = { case -> "действие: ${case.arg1}" },
        case(
            arg1 = ConfirmAction.Observe,
            arg2 = emptyList(),
            arg3 = ConfirmState(order = makeKettleOrder()),
        ),
        case(
            arg1 = ConfirmAction.Close,
            arg2 = listOf(ConfirmNavigation.Closed),
            arg3 = ConfirmState(),
        ),
    ) { action, expectedNews, expectedState ->
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(action)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(expectedNews) }
                feature.state
                    .value shouldBe expectedState
            }
        }
    }

    // Второе нажатие приходит раньше, чем обработано первое.
    given(name = "«Оплатить» нажато дважды подряд") {
        `when` {
            runTest {
                feature.test(this) { _ ->
                    accept(ConfirmAction.Pay)
                    accept(ConfirmAction.Pay)
                    advanceUntilIdle()
                }
            }
            then {
                verifySequence {
                    session.pay(KETTLE_ORDER_ID)
                    storage.markPaid(KETTLE_ORDER_ID)
                }
            }
        }
    }
})
