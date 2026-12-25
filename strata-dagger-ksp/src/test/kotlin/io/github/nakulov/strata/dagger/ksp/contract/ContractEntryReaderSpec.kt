package io.github.nakulov.strata.dagger.ksp.contract

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.kotest.core.spec.style.BehaviorSpec

class ContractEntryReaderSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "@ContractEntry: ${case.arg1}" },
        case(
            arg1 = "на функции с другим результатом",
            arg2 = makeTextContract(),
            arg3 = makeNotContractError(),
        ),
        case(
            arg1 = "на функции без результата",
            arg2 = makeUnitContract(),
            arg3 = makeNotContractError(),
        ),
        case(
            arg1 = "на функции с параметром",
            arg2 = makeParameterContract(),
            arg3 = makeNotContractError(),
        ),
        case(
            arg1 = "на функции с параметром типа",
            arg2 = makeGenericContract(),
            arg3 = makeNotContractError(),
        ),
        case(
            arg1 = "на функции-расширении",
            arg2 = makeExtensionContract(),
            arg3 = makeNotContractError(),
        ),
        case(
            arg1 = "на функции внутри объекта",
            arg2 = makeNestedContract(),
            arg3 = makeNotContractError(),
        ),
        case(
            arg1 = "контракт может быть null",
            arg2 = makeNullableContract(),
            arg3 = makeNotContractError(),
        ),
        case(
            arg1 = "контракт может быть null через typealias",
            arg2 = makeNullableAliasContract(),
            arg3 = makeNotContractError(),
        ),
        case(
            arg1 = "на private-функции",
            arg2 = makePrivateContract(),
            arg3 = makePrivateContractError(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(code).outcome }
    }
})
