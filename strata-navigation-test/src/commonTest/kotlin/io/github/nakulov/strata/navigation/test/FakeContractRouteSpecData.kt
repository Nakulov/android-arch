package io.github.nakulov.strata.navigation.test

const val FAKE_CONTRACT_INPUT = 7L

fun makeFakeContractRoute(): FakeContractRoute<Long> {
    return FakeContractRoute(input = FAKE_CONTRACT_INPUT)
}
