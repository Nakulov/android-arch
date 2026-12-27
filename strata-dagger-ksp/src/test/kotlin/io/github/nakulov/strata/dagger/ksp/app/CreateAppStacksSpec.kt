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
    ) { _, compiled ->
        shouldReturnTest(expected = makeCompiled()) { compiled.outcome }
    }

    shouldReturnTest(expected = STACK_MODULES_CODE, options = TestOptions(name = "модуль с модулями стека")) {
        library.files["FilterStackModules.kt"]
    }

    given(name = "приложение с двумя стеками и маршрутом в обоих") {
        val app = compileWithLibrary(library, makeTwoStacksApp())
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            app.outcome
        }
        shouldReturnTest(expected = TWO_STACKS_MODULE_CODE, options = TestOptions(name = "текст StrataAppModule")) {
            app.files["StrataAppModule.kt"]
        }
    }
})
