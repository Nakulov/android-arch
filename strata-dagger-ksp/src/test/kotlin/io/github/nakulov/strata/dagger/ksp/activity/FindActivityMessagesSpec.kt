package io.github.nakulov.strata.dagger.ksp.activity

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileAndroid
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class FindActivityMessagesSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "Activity с ошибкой: ${case.arg1}" },
        case(
            arg1 = "нет @ActivityEntry",
            arg2 = makeForgottenActivity(),
            arg3 = makeForgottenActivityError(),
        ),
        case(
            arg1 = "@ActivityEntry не на наследнике InjectedActivity",
            arg2 = makeNotActivity(),
            arg3 = makeNotActivityError(),
        ),
        case(
            arg1 = "@ActivityEntry на абстрактной базе",
            arg2 = makeAbstractActivity(),
            arg3 = makeAbstractActivityError(),
        ),
        // Все ошибки сразу: иначе их пришлось бы исправлять по одной за сборку.
        case(
            arg1 = "private класс и стек, @ScreenScope на View, @StackScope на частях",
            arg2 = makeMistakenActivity(),
            arg3 = makeMistakenActivityErrors(),
        ),
        case(
            arg1 = "приложению: в стеке Activity нет экранов",
            arg2 = makeEmptyStackActivity(),
            arg3 = makeEmptyStackActivityErrors(),
        ),
        case(
            arg1 = "приложению: стек Activity не найден",
            arg2 = makeMissingStackActivity(),
            arg3 = makeMissingStackActivityErrors(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileAndroid(SCREEN_CODE, code).outcome }
    }

    withGivens(
        nameFn = { case -> "ошибки нет: ${case.arg1}" },
        case(arg1 = "абстрактная база без @ActivityEntry", arg2 = makeBaseActivity()),
        case(arg1 = "обычная Activity без InjectedActivity", arg2 = makePlainAndroidActivity()),
    ) { _, code ->
        shouldReturnTest(expected = makeCompiled()) { compileAndroid(SCREEN_CODE, code).outcome }
    }
})
