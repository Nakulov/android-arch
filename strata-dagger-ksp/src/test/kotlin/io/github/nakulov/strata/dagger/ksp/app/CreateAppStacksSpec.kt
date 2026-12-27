package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.fixture.compileWithLibrary
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class CreateAppStacksSpec : BehaviorSpec({
    // Модуль со своим стеком, подключённый к приложению.
    val library = compileEntry(SCREEN_CODE, STACK_LIBRARY_CODE)

    withGivens(
        nameFn = { case -> case.arg1 },
        case(arg1 = "модуль со стеком собирается", arg2 = library),
        case(
            arg1 = "два стека с одним именем в разных пакетах",
            arg2 = compileWithLibrary(library, makeSameNameStacksApp()),
        ),
        case(
            arg1 = "стеки одного пакета, имена которых отличаются только суффиксом Stack",
            arg2 = compileEntry(SCREEN_CODE, makeSuffixStacksApp()),
        ),
    ) { _, compiled ->
        shouldReturnTest(expected = makeCompiled()) { compiled.outcome }
    }

    withGivens(
        nameFn = { case -> "приложение: ${case.arg1}" },
        case(
            arg1 = "два стека и маршрут в обоих",
            arg2 = compileWithLibrary(library, makeTwoStacksApp()),
            arg3 = TWO_STACKS_MODULE_CODE,
        ),
        case(
            arg1 = "вложенный стек со своим модулем, имя не кончается на Stack",
            arg2 = compileEntry(SCREEN_CODE, makeNestedStackApp()),
            arg3 = NESTED_STACK_MODULE_CODE,
        ),
    ) { _, app, expected ->
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            app.outcome
        }
        shouldReturnTest(expected, options = TestOptions(name = "текст StrataAppModule")) {
            app.files["StrataAppModule.kt"]
        }
    }
})
