package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.fixture.compileWithLibrary
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class FindHiddenStacksSpec : BehaviorSpec({
    shouldReturnTest(
        expected = makeHiddenStack(),
        options = TestOptions(name = "internal-стек подключённого модуля"),
    ) {
        val library = compileEntry(SCREEN_CODE, HIDDEN_STACK_CODE)
        compileWithLibrary(library, BARE_APP_CODE).outcome
    }

    shouldReturnTest(expected = makeCompiled(), options = TestOptions(name = "internal-стек самого приложения")) {
        val app = compileEntry(
            SCREEN_CODE,
            HIDDEN_STACK_CODE,
            EMPTY_APP_CODE,
        )
        app.outcome
    }
})
