package io.github.nakulov.strata.navigation.contract

import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.TestRoute
import io.kotest.core.spec.style.BehaviorSpec

class ScreenContractSpec : BehaviorSpec({
    val contract = ScreenContract<Unit> { _ -> TestRoute.Home }

    shouldReturnTest(expected = TestRoute.Home) {
        contract.createRoute()
    }
})
