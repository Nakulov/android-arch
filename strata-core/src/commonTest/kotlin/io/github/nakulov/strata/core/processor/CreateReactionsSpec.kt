package io.github.nakulov.strata.core.processor

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.fixture.FIRST_ID
import io.github.nakulov.strata.core.fixture.INITIAL_STATE
import io.github.nakulov.strata.core.fixture.TestEffect
import io.github.nakulov.strata.core.fixture.TestNews
import io.kotest.core.spec.style.BehaviorSpec

class CreateReactionsSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "${case.arg1}" },
        case(arg1 = TestEffect.Loaded(id = FIRST_ID), arg2 = listOf(Reaction.Out(news = TestNews(id = FIRST_ID)))),
        case(arg1 = TestEffect.Skipped, arg2 = emptyList()),
    ) { effect, expected ->
        shouldReturnTest(expected) {
            makeLoadedReactions().process(INITIAL_STATE, effect)
        }
    }
    shouldThrowWithMessageTest<IllegalArgumentException>(message = "Вторая реакция для Loaded") {
        makeDuplicateReactions()
    }
})
