package io.github.nakulov.strata.dagger.ksp

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.fixture.compileAndroid
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.kotest.core.spec.style.BehaviorSpec

class ScreenEntryProcessorSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "созданный файл: ${case.arg1}" },
        case(
            arg1 = "SearchEntryModule.kt",
            arg2 = makePlainEntry(),
            arg3 = PLAIN_MODULE_CODE,
        ),
        case(
            arg1 = "FoundItemEntryModule.kt",
            arg2 = makeParamsEntry(),
            arg3 = PARAMS_MODULE_CODE,
        ),
        // Только по тексту виден тип результата: без `_` созданный код тоже собирается.
        case(
            arg1 = "PickerEntryModule.kt",
            arg2 = makeResultEntry(),
            arg3 = RESULT_MODULE_CODE,
        ),
    ) { fileName, entry, expected ->
        val compiled = compileEntry(SCREEN_CODE, entry)
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            compiled.outcome
        }
        shouldReturnTest(expected, options = TestOptions(name = "текст")) {
            compiled.files[fileName]
        }
        // Фабрика приходит из strata-dagger: созданная заново повторилась бы в приложении из двух модулей.
        shouldReturnTest(expected = null, options = TestOptions(name = "без фабрики ScreenParts")) {
            compiled.files["ScreenParts_Factory.java"]
        }
    }

    shouldReturnTest(expected = INDEX_CODE, options = TestOptions(name = "указатель на модуль экрана")) {
        compileEntry(SCREEN_CODE, makePlainEntry()).files["search_SearchEntryModule.kt"]
    }

    withGivens(
        nameFn = { case -> "объявление: ${case.arg1}" },
        case(
            arg1 = "сложный тип в params",
            arg2 = makeComplexParamsEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "во ViewModel своё действие connect с параметром",
            arg2 = makeConnectActionEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "во ViewModel своя функция connect без параметров",
            arg2 = makeConnectFunctionEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "маршрут и ViewModel через typealias",
            arg2 = makeAliasEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "два маршрута на один экран",
            arg2 = makeTwoRoutesEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "Router — параметр базовой ViewModel",
            arg2 = makeBaseViewModelEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "Router создаёт другой процессор",
            arg2 = makeGeneratedRouterEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "базовую ViewModel создаёт другой процессор",
            arg2 = makeGeneratedViewModelEntry(),
            arg3 = makeCompiled(),
        ),
        case(
            arg1 = "ViewModel не существует",
            arg2 = makeMissingViewModelEntry(),
            arg3 = makeMissingViewModel(),
        ),
        case(
            arg1 = "@ScreenEntry на строке",
            arg2 = makeTextEntry(),
            arg3 = makeNotScreenEntry(),
        ),
        case(
            arg1 = "объявление внутри объекта",
            arg2 = makeNestedEntry(),
            arg3 = makeNotScreenEntry(),
        ),
        case(
            arg1 = "маршрут через @Inject",
            arg2 = makeRouteInjectedEntry(),
            arg3 = makeMissingRoute(),
        ),
        case(
            arg1 = "@ScreenScope на Router",
            arg2 = makeScopedRouterEntry(),
            arg3 = makeMissingRouterParts(),
        ),
    ) { _, entry, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, entry).outcome }
    }

    shouldReturnTest(
        expected = makeMissingStackActivityErrors(),
        options = TestOptions(name = "приложению: стек Activity не найден"),
    ) {
        compileAndroid(SCREEN_CODE, makeMissingStackActivity()).outcome
    }
})
