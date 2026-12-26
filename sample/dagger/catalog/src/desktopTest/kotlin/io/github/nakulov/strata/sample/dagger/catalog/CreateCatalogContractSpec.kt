package io.github.nakulov.strata.sample.dagger.catalog

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.contract.createRoute
import io.github.nakulov.strata.sample.dagger.catalog.main.router.CatalogRoute
import io.kotest.core.spec.style.BehaviorSpec

class CreateCatalogContractSpec : BehaviorSpec({
    shouldReturnTest(expected = CatalogRoute, options = TestOptions(name = "контракт ведёт в каталог")) {
        createCatalogContract().createRoute()
    }
})
