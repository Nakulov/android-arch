package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductAction
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductParams
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductNavigation
import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductEvent
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import io.github.nakulov.strata.screen.news.ScreenNews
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
class ProductFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<ScreenNews>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val products = mockk<ProductStorage> {
        every { getProduct(MUG_ID) } returns makeMug()
    }
    val orders = mockk<OrderStorage> {
        justRun { addOrder(any()) }
    }
    val actor = ProductActor(
        params = ProductParams(id = MUG_ID),
        products = products,
        orders = orders,
    )
    val feature = ProductFeature(actor)

    withGivens(
        nameFn = { case -> "действия: ${case.arg1}" },
        case(
            arg1 = listOf(ProductAction.Load),
            arg2 = emptyList(),
            arg3 = ProductState(product = makeMug()),
        ),
        case(
            arg1 = listOf(ProductAction.Increase, ProductAction.Increase),
            arg2 = emptyList(),
            arg3 = ProductState(quantity = 3),
        ),
        case(
            arg1 = listOf(ProductAction.Increase, ProductAction.Decrease),
            arg2 = emptyList(),
            arg3 = ProductState(quantity = 1),
        ),
        // Меньше одного не бывает: лишнее «−» фича пропускает.
        case(
            arg1 = listOf(ProductAction.Decrease),
            arg2 = emptyList(),
            arg3 = ProductState(quantity = 1),
        ),
        case(
            arg1 = listOf(ProductAction.Close),
            arg2 = listOf(ProductNavigation.Closed),
            arg3 = ProductState(),
        ),
    ) { actions, expectedNews, expectedState ->
        `when` {
            runTest {
                feature.test(this) { news ->
                    actions.forEach { action -> accept(action) }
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

    given(name = "заказаны две штуки") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ProductAction.Increase)
                    advanceUntilIdle()
                    accept(ProductAction.Order)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { orders.addOrder(makeMugOrder()) }
                verifySequence { newsConsumer(listOf(ProductEvent.Ordered)) }
                feature.state
                    .value shouldBe ProductState(quantity = 2)
            }
        }
    }
})
