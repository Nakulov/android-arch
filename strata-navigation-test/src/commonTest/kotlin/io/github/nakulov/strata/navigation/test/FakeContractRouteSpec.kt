package io.github.nakulov.strata.navigation.test

import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.contract.ResultScreenContract
import io.kotest.core.spec.style.BehaviorSpec

class FakeContractRouteSpec : BehaviorSpec({
    // Фейк подходит и контракту с результатом: ResultRoute<Nothing> — подтип ResultRoute<O>.
    val contract = ResultScreenContract<Long, NavigationResult> { input -> FakeContractRoute(input = input) }

    shouldReturnTest(expected = makeFakeContractRoute()) {
        contract.createRoute(FAKE_CONTRACT_INPUT)
    }
    shouldReturnTest(expected = makeOtherFakeContractRoute()) {
        contract.createRoute(OTHER_FAKE_CONTRACT_INPUT)
    }
})
