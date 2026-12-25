package io.github.nakulov.strata.dagger.ksp.contract

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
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
