package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class ContainerContentReaderSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "контейнер: ${case.arg1}" },
        case(arg1 = "с данными из маршрута", arg2 = makeParamsContainer()),
        case(arg1 = "с результатом", arg2 = makeResultContainer()),
        case(arg1 = "без навигации", arg2 = makeNoNavigationContainer()),
        case(arg1 = "со своим модулем", arg2 = makeModulesContainer()),
        case(arg1 = "стеки через typealias", arg2 = makeAliasContainer()),
    ) { _, code ->
        shouldReturnTest(expected = makeCompiled()) { compileEntry(SCREEN_CODE, code).outcome }
    }

    // Проверка View и ViewModel та же, что у экрана: здесь — что контейнер через неё проходит.
    withGivens(
        nameFn = { case -> "ошибка контейнера: ${case.arg1}" },
        case(
            arg1 = "View не подходит к ViewModel",
            arg2 = makeOtherViewContainer(),
            arg3 = makeOtherViewContainerError(),
        ),
        case(
            arg1 = "@ScreenScope на View",
            arg2 = makeScopedViewContainer(),
            arg3 = makeScopedViewContainerError(),
        ),
        // Эту ошибку находит компилятор: View контейнера — не StrataView.
        case(
            arg1 = "View контейнера в createScreenEntry",
            arg2 = makeContainerViewScreen(),
            arg3 = makeContainerViewScreenError(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
    }

    given(name = "контейнер без данных") {
        val compiled = compileEntry(SCREEN_CODE, makePlainContainer())
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            compiled.outcome
        }
        shouldReturnTest(expected = CONTAINER_MODULE_CODE, options = TestOptions(name = "текст")) {
            compiled.files["HomeEntryModule.kt"]
        }
    }
})
