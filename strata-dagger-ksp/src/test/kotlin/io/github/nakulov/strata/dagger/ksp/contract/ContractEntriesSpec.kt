package io.github.nakulov.strata.dagger.ksp.contract

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.fixture.compileWithLibrary
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class ContractEntriesSpec : BehaviorSpec({
    // Модуль с двумя контрактами, один из них — internal.
    val library = compileEntry(SCREEN_CODE, CONTRACT_LIBRARY_CODE)

    given(name = "контракт в модуле экрана") {
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "модуль собирается")) {
            library.outcome
        }
        shouldReturnTest(expected = CONTRACT_MODULE_CODE, options = TestOptions(name = "созданный модуль Dagger")) {
            library.files["CreateOrdersContractModule.kt"]
        }
        shouldReturnTest(expected = CONTRACT_INDEX_CODE, options = TestOptions(name = "указатель")) {
            library.files["orders_CreateOrdersContractModule.kt"]
        }
    }

    given(name = "приложение со своим контрактом и подключённым") {
        val app = compileWithLibrary(library, makeContractsApp())
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            app.outcome
        }
        shouldReturnTest(expected = CONTRACTS_APP_MODULE_CODE, options = TestOptions(name = "текст StrataAppModule")) {
            app.files["StrataAppModule.kt"]
        }
    }

    withGivens(
        nameFn = { case -> "контракт приложения: ${case.arg1}" },
        case(
            arg1 = "тип создаёт другой процессор",
            arg2 = makeGeneratedContractApp(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "тип не найден",
            arg2 = makeMissingContractApp(),
            arg3 = makeMissingContractError(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
    }

    withGivens(
        nameFn = { case -> "компонент получает контракт: ${case.arg1}" },
        case(arg1 = "с входом", arg2 = makeInputContract()),
        case(arg1 = "с результатом", arg2 = makeResultContract()),
        case(arg1 = "сам ScreenContract", arg2 = makeBareContract()),
        case(arg1 = "через typealias", arg2 = makeAliasContract()),
        case(arg1 = "тип создаёт другой процессор", arg2 = makeGeneratedContract()),
    ) { _, code ->
        shouldReturnTest(expected = makeCompiled()) { compileEntry(SCREEN_CODE, code).outcome }
    }
})
