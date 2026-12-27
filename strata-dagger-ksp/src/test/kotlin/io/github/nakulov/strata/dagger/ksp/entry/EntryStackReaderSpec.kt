package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.kotest.core.spec.style.BehaviorSpec

class EntryStackReaderSpec : BehaviorSpec({
    shouldReturnTest(
        expected = makeMissingStackError(),
        options = TestOptions(name = "стека экрана не существует"),
    ) {
        compileEntry(SCREEN_CODE, MISSING_STACK_CODE).outcome
    }
})
