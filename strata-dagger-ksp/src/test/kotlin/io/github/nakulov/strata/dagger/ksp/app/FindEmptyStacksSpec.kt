package io.github.nakulov.strata.dagger.ksp.app

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.dagger.ksp.SCREEN_CODE
import io.github.nakulov.strata.dagger.ksp.fixture.compileEntry
import io.kotest.core.spec.style.BehaviorSpec

class FindEmptyStacksSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "компонент просит стек без экранов: ${case.arg1}" },
        case(arg1 = "функцией", arg2 = "fun getEmptyStack(): StackFactory<EmptyStack>"),
        case(arg1 = "свойством", arg2 = "val emptyStack: StackFactory<EmptyStack>"),
        case(arg1 = "через typealias", arg2 = "fun getEmptyStack(): EmptyStackFactory"),
    ) { _, request ->
        shouldReturnTest(expected = makeEmptyStack()) {
            compileEntry(SCREEN_CODE, makeEmptyStackApp(request)).outcome
        }
    }
})
