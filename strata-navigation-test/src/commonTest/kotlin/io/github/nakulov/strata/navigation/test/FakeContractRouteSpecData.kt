package io.github.nakulov.strata.navigation.test

const val FAKE_CONTRACT_INPUT = 7L
const val OTHER_FAKE_CONTRACT_INPUT = 8L

fun makeFakeContractRoute(): FakeContractRoute<Long> {
    return FakeContractRoute(input = FAKE_CONTRACT_INPUT)
}

fun makeOtherFakeContractRoute(): FakeContractRoute<Long> {
    return FakeContractRoute(input = OTHER_FAKE_CONTRACT_INPUT)
}
