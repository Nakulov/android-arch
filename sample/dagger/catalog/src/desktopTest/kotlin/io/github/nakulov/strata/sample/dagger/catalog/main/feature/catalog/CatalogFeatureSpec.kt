package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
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

    withGivens(
        nameFn = { case -> "переход: ${case.arg1}" },
        case(arg1 = CatalogAction.OpenProduct(id = 2), arg2 = CatalogNavigation.OpenProduct(id = 2)),
        case(arg1 = CatalogAction.OpenOrders, arg2 = CatalogNavigation.OpenOrders),
    ) { action, navigation ->
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(action)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(navigation)) }
                feature.state
                    .value shouldBe CatalogState(products = emptyList())
            }
        }
    }
})
