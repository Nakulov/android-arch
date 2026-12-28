package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileAndroid
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class ActivityRouteReaderSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "маршрут в Activity ${case.arg1}" },
        case(
            arg1 = "без результата",
            arg2 = makePlainActivityRoute(),
            arg3 = PLAIN_ACTIVITY_CODE,
        ),
        case(
            arg1 = "с результатом",
            arg2 = makeResultActivityRoute(),
            arg3 = RESULT_ACTIVITY_CODE,
        ),
    ) { _, code, expected ->
        val compiled = compileAndroid(SCREEN_CODE, code)
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            compiled.outcome
        }
        shouldReturnTest(expected, options = TestOptions(name = "текст модуля")) {
            compiled.files["ExternalEntryModule.kt"]
        }
    }
    withGivens(
        nameFn = { case -> "ошибка: ${case.arg1}" },
        case(
            arg1 = "объявление private",
            arg2 = makePrivateActivityRoute(),
            arg3 = makePrivateActivityRouteMessages(),
        ),
        case(
            arg1 = "modules без контракта",
            arg2 = makeUselessModulesRoute(),
            arg3 = makeUselessModulesMessages(),
        ),
        case(
            arg1 = "объявление внутри объекта",
            arg2 = makeNestedActivityRoute(),
            arg3 = makeNestedActivityRouteMessages(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileAndroid(SCREEN_CODE, code).outcome }
    }
})
