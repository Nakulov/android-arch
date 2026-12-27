package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.fixture.compileWithLibrary
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class CreateAppStacksSpec : BehaviorSpec({
    // Модуль со своим стеком, подключённый к приложению.
    val library = compileEntry(SCREEN_CODE, STACK_LIBRARY_CODE)

    shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "модуль со стеком собирается")) {
        library.outcome
    }

    given(name = "приложение с двумя стеками") {
        val app = compileWithLibrary(library, makeTwoStacksApp())
        shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "собирается с Dagger")) {
            app.outcome
        }
        shouldReturnTest(expected = TWO_STACKS_MODULE_CODE, options = TestOptions(name = "текст StrataAppModule")) {
            app.files["StrataAppModule.kt"]
        }
    }

    shouldReturnTest(
        expected = makeCompiled(),
        options = TestOptions(name = "два стека с одним именем в разных пакетах"),
    ) {
        compileWithLibrary(library, makeSameNameStacksApp()).outcome
    }
})
