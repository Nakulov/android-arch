package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductAction
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductParams
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductNavigation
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
class ProductFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<ProductNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val products = mockk<ProductStorage> {
        every { getProduct(MUG_ID) } returns makeMug()
    }
    val feature = ProductFeature(ProductActor(ProductParams(id = MUG_ID), products))

    given(name = "товар загружен по номеру из params") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ProductAction.Load)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe ProductState(product = makeMug())
            }
        }
    }

    given(name = "карточка закрыта") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(ProductAction.Close)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(ProductNavigation.Close)) }
                feature.state
                    .value shouldBe ProductState()
            }
        }
    }
})
