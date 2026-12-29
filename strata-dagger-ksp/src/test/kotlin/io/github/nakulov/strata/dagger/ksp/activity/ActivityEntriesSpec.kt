package io.github.nakulov.strata.dagger.ksp.activity

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileAndroid
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class ActivityEntriesSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "Activity ${case.arg1}" },
        case(
            arg1 = "с данными, своим Router, модулем и полем",
            arg2 = makeFullActivity(),
            arg3 = FULL_ACTIVITY_CODE,
        ),
        case(
            arg1 = "без данных и переходов",
            arg2 = makePlainActivity(),
            arg3 = PLAIN_ACTIVITY_CODE,
        ),
        // Типы частей и данных называют базовые классы, поле — тоже у базового, а сам наследник пуст.
        case(
            arg1 = "через свои базовые классы с полем и typealias",
            arg2 = makeInheritedActivity(),
            arg3 = FULL_ACTIVITY_CODE,
        ),
        case(
            arg1 = "со своей перегрузкой createParams",
            arg2 = makeOverloadedActivity(),
            arg3 = FULL_ACTIVITY_CODE,
        ),
    ) { _, code, expected ->
        val compiled = compileAndroid(SCREEN_CODE, code)
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            compiled.outcome
        }
        shouldReturnTest(expected, options = TestOptions(name = "текст модуля")) {
            compiled.files["MainActivityEntryModule.kt"]
        }
    }

    withGivens(
        nameFn = { case -> "указатель: ${case.arg1}" },
        case(
            arg1 = "Activity верхнего уровня",
            arg2 = makeFullActivity(),
            arg3 = ACTIVITY_INDEX_CODE,
        ),
        // При запуске Activity ищет себя по имени для JVM: вложенный класс отделён знаком $.
        case(
            arg1 = "Activity внутри объекта",
            arg2 = makeNestedActivity(),
            arg3 = NESTED_ACTIVITY_INDEX_CODE,
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) {
            compileAndroid(SCREEN_CODE, code).files["search_MainActivityEntryModule.kt"]
        }
    }

    shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "тип данных создаёт другой процессор")) {
        compileAndroid(SCREEN_CODE, makeGeneratedParams()).outcome
    }

    withGivens(
        nameFn = { case -> "класс без @ActivityEntry: ${case.arg1}" },
        case(
            arg1 = "наследник InjectedActivity",
            arg2 = makeForgottenActivity(),
            arg3 = makeForgottenActivityError(),
        ),
        case(
            arg1 = "абстрактная база",
            arg2 = makeBaseActivity(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "обычная Activity без InjectedActivity",
            arg2 = makePlainAndroidActivity(),
            arg3 = makeCompiled(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileAndroid(SCREEN_CODE, code).outcome }
    }
})
