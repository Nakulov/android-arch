package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class CustomContentReaderSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "свой класс экрана: ${case.arg1}" },
        case(arg1 = "с данными из маршрута", arg2 = makeParamsScreen()),
        case(arg1 = "с результатом", arg2 = makeResultScreen()),
        case(arg1 = "без навигации", arg2 = makeNoNavigationScreen()),
        case(arg1 = "через два базовых класса", arg2 = makeTwoBasesScreen()),
        case(arg1 = "через typealias", arg2 = makeAliasScreen()),
        case(arg1 = "с параметром типа", arg2 = makeGenericScreen()),
        case(arg1 = "Router создаёт другой процессор", arg2 = makeGeneratedRouterScreen()),
    ) { _, code ->
        shouldReturnTest(expected = makeCompiled()) { compileEntry(SCREEN_CODE, code).outcome }
    }

    given(name = "экран без данных") {
        val compiled = compileEntry(SCREEN_CODE, makeCustomScreen())
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            compiled.outcome
        }
        shouldReturnTest(expected = CUSTOM_MODULE_CODE, options = TestOptions(name = "текст")) {
            compiled.files["SearchEntryModule.kt"]
        }
    }
})
