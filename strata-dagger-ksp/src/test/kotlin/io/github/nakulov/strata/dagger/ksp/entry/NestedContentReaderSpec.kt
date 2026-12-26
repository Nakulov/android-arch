package io.github.nakulov.strata.dagger.ksp.entry

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.github.nakulov.strata.dagger.ksp.makeCompiled
import io.kotest.core.spec.style.BehaviorSpec

class NestedContentReaderSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "экран с ViewModel контейнера: ${case.arg1}" },
        case(arg1 = "из View и ViewModel", arg2 = makeNestedScreen()),
        case(arg1 = "с результатом", arg2 = makeResultNestedScreen()),
        case(arg1 = "со своим классом", arg2 = makeCustomNestedScreen()),
        case(arg1 = "ViewModel контейнера через typealias", arg2 = makeAliasNestedScreen()),
    ) { _, code ->
        shouldReturnTest(expected = makeCompiled()) { compileEntry(SCREEN_CODE, code).outcome }
    }
})
