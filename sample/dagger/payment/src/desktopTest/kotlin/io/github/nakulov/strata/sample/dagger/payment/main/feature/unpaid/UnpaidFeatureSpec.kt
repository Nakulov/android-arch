package io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidAction
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidState
import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidNavigation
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
class UnpaidFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<UnpaidNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val storage = mockk<OrderStorage> {
        every { observeOrders() } returns flowOf(listOf(makePaidMugOrder(), makeKettleOrder()))
    }
    val feature = UnpaidFeature(UnpaidActor(storage))

    withGivens(
        nameFn = { case -> "действие: ${case.arg1}" },
        case(
            arg1 = UnpaidAction.Observe,
            arg2 = emptyList(),
            arg3 = UnpaidState(orders = listOf(makeKettleOrder())),
        ),
        case(
            arg1 = UnpaidAction.OpenOrder(orderId = KETTLE_ORDER_ID),
            arg2 = listOf(UnpaidNavigation.OpenConfirm(orderId = KETTLE_ORDER_ID)),
            arg3 = UnpaidState(orders = emptyList()),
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
})
