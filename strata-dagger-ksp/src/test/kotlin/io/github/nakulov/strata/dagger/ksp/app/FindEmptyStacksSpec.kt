package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.kotest.core.spec.style.BehaviorSpec

class FindEmptyStacksSpec : BehaviorSpec({
    shouldReturnTest(
        expected = makeEmptyStack(),
        options = TestOptions(name = "компонент просит стек без экранов"),
    ) {
        compileEntry(SCREEN_CODE, EMPTY_STACK_APP_CODE).outcome
    }
})
