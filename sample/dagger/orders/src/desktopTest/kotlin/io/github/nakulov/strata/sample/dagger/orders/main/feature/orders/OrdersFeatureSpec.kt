package io.github.nakulov.strata.sample.dagger.orders.main.feature.orders

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersAction
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersState
import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersNavigation
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class OrdersFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val storage = mockk<OrderStorage>()
    val feature = OrdersFeature(OrdersActor(storage))

    withGivens(
        nameFn = { case -> "хранилище отдало по очереди: ${case.arg1}" },
        case(arg1 = listOf(emptyList()), arg2 = OrdersState(orders = emptyList())),
        case(arg1 = listOf(makeKettleOrders()), arg2 = OrdersState(orders = makeKettleOrders())),
        case(arg1 = listOf(emptyList(), makeKettleOrders()), arg2 = OrdersState(orders = makeKettleOrders())),
    ) { orders, expected ->
        every { storage.observeOrders() } returns orders.asFlow()
        `when` {
            runTest {
                feature.test(this) { _ ->
                    accept(OrdersAction.Observe)
                    advanceUntilIdle()
                }
            }
            then {
                feature.state
                    .value shouldBe expected
            }
        }
    }

    given(name = "нажата оплата заказа 5") {
        val newsConsumer = mockk<(List<OrdersNavigation>) -> Unit> {
            justRun { this@mockk(any()) }
        }
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(OrdersAction.OpenPayment(orderId = 5))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(OrdersNavigation.OpenPayment(orderId = 5))) }
                feature.state
                    .value shouldBe OrdersState(orders = emptyList())
            }
        }
    }
})
