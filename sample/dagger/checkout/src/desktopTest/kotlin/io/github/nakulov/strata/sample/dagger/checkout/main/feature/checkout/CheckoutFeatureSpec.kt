package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutAction
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutParams
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutState
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutNavigation
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class CheckoutFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<CheckoutNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val products = mockk<ProductStorage> {
        every { getProduct(KETTLE_ID) } returns makeKettle()
    }
    val orders = mockk<OrderStorage> {
        justRun { addOrder(any()) }
    }
    val params = CheckoutParams(productId = KETTLE_ID, quantity = 3)
    val actor = CheckoutActor(
        params,
        products,
        orders,
    )
    val feature = CheckoutFeature(params, actor)

    withGivens(
        nameFn = { case -> "действие: ${case.arg1}" },
        case(
            arg1 = CheckoutAction.Load,
            arg2 = emptyList(),
            arg3 = CheckoutState(quantity = 3, product = makeKettle()),
        ),
        case(
            arg1 = CheckoutAction.SelectDelivery(delivery = DeliveryModel.COURIER),
            arg2 = emptyList(),
            arg3 = CheckoutState(quantity = 3, delivery = DeliveryModel.COURIER),
        ),
        case(
            arg1 = CheckoutAction.OpenReview,
            arg2 = listOf(CheckoutNavigation.OpenReview),
            arg3 = CheckoutState(quantity = 3),
        ),
        case(
            arg1 = CheckoutAction.ReturnToDelivery,
            arg2 = listOf(CheckoutNavigation.ReturnToDelivery),
            arg3 = CheckoutState(quantity = 3),
        ),
        case(
            arg1 = CheckoutAction.Close,
            arg2 = listOf(CheckoutNavigation.Closed),
            arg3 = CheckoutState(quantity = 3),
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

    // Второе нажатие успевает прийти до закрытия экрана.
    given(name = "выбран курьер, «Оформить» нажато дважды") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(CheckoutAction.SelectDelivery(delivery = DeliveryModel.COURIER))
                    advanceUntilIdle()
                    accept(CheckoutAction.Order)
                    advanceUntilIdle()
                    accept(CheckoutAction.Order)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { orders.addOrder(makeCourierOrder()) }
                verifySequence { newsConsumer(listOf(CheckoutNavigation.Finished)) }
            }
        }
    }

    // Второе нажатие приходит раньше, чем обработано первое.
    given(name = "выбран курьер, два «Оформить» подряд") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(CheckoutAction.SelectDelivery(delivery = DeliveryModel.COURIER))
                    advanceUntilIdle()
                    accept(CheckoutAction.Order)
                    accept(CheckoutAction.Order)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { orders.addOrder(makeCourierOrder()) }
                verifySequence { newsConsumer(listOf(CheckoutNavigation.Finished)) }
            }
        }
    }
})
