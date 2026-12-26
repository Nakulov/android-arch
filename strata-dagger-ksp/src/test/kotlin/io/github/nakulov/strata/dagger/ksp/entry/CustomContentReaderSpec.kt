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

    withGivens(
        nameFn = { case -> "свой класс контейнера: ${case.arg1}" },
        case(
            arg1 = "без данных",
            arg2 = makeCustomContainer(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "с данными из маршрута",
            arg2 = makeParamsCustomContainer(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "с результатом",
            arg2 = makeResultCustomContainer(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "через базовый класс",
            arg2 = makeBaseCustomContainer(),
            arg3 = makeCompiled(),
        ),
        // Проверка класса та же, что у экрана: здесь — что контейнер через неё проходит.
        case(
            arg1 = "без @Inject",
            arg2 = makeManualContainer(),
            arg3 = makeManualContainerError(),
        ),
        case(
            arg1 = "с @ScreenScope",
            arg2 = makeScopedContainer(),
            arg3 = makeScopedContainerError(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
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
