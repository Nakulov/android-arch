package io.github.nakulov.strata.dagger.ksp.stack

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.app.STACK_LIBRARY_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class StackModulesEntriesSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "стек: ${case.arg1}" },
        case(
            arg1 = "@StackModules не на стеке",
            arg2 = NOT_STACK_CODE,
            arg3 = makeNotStack(),
        ),
        case(
            arg1 = "@StackModules без модулей",
            arg2 = NO_MODULES_CODE,
            arg3 = makeCompiled(),
        ),
    ) { _, code, expected ->
        shouldReturnTest(expected) { compileEntry(SCREEN_CODE, code).outcome }
    }

    shouldReturnTest(expected = STACK_MODULES_CODE, options = TestOptions(name = "модуль с модулями стека")) {
        val library = compileEntry(SCREEN_CODE, STACK_LIBRARY_CODE)
        library.files["FilterStackModules.kt"]
    }
})
