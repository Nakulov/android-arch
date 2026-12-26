package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogAction
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogState
import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogNavigation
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
class CatalogFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<CatalogNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val storage = mockk<ProductStorage> {
        every { getProducts() } returns makeCatalogProducts()
    }
    val feature = CatalogFeature(CatalogActor(storage))

    given(name = "товары загружены") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(CatalogAction.Load)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(emptyList()) }
                feature.state
                    .value shouldBe CatalogState(products = makeCatalogProducts())
            }
        }
    }

    given(name = "товар выбран") {
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(CatalogAction.OpenProduct(id = 2))
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(CatalogNavigation.OpenProduct(id = 2))) }
                feature.state
                    .value shouldBe CatalogState(products = emptyList())
            }
        }
    }
})
