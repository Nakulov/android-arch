package io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog

import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogAction
import io.github.nakulov.strata.sample.dagger.catalog.main.feature.catalog.model.CatalogState
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val storage = mockk<ProductStorage> {
        every { getProducts() } returns makeCatalogProducts()
    }
    val feature = CatalogFeature(CatalogActor(storage))

    given(name = "товары загружены") {
        `when` {
            runTest {
                feature.test(this) { _ ->
                    accept(CatalogAction.Load)
                    advanceUntilIdle()
                }
            }
            then {
                feature.state
                    .value shouldBe CatalogState(products = makeCatalogProducts())
            }
        }
    }
})
