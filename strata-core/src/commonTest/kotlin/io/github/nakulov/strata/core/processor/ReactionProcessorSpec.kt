package io.github.nakulov.strata.core.processor

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.fixture.FIRST_ID
import io.github.nakulov.strata.core.fixture.INITIAL_STATE
import io.github.nakulov.strata.core.fixture.SECOND_ID
import io.github.nakulov.strata.core.fixture.TestAction
import io.github.nakulov.strata.core.fixture.TestEffect
import io.github.nakulov.strata.core.fixture.TestNews
import io.kotest.core.spec.style.BehaviorSpec

class ReactionProcessorSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "${case.arg1}, состояние ${case.arg2}" },
        case(
            arg1 = TestEffect.Loaded(id = FIRST_ID),
            arg2 = INITIAL_STATE,
            arg3 = listOf(
                Reaction.Out(news = TestNews(id = FIRST_ID)),
                Reaction.Out(news = TestNews(id = INITIAL_STATE)),
                Reaction.Next(action = TestAction.Reload),
            ),
        ),
        case(
            arg1 = TestEffect.Ignored,
            arg2 = INITIAL_STATE,
            arg3 = emptyList(),
        ),
        case(
            arg1 = TestEffect.Skipped,
            arg2 = INITIAL_STATE,
            arg3 = emptyList(),
        ),
        case(
            arg1 = TestEffect.Failed.Network,
            arg2 = INITIAL_STATE,
            arg3 = listOf(Reaction.Out(news = TestNews(id = FIRST_ID)), Reaction.Out(news = TestNews(id = SECOND_ID))),
        ),
    ) { effect, state, expected ->
        shouldReturnTest(expected) {
            makeProcessor().process(state, effect)
        }
    }
    shouldThrowWithMessageTest<IllegalArgumentException>(message = "Вторая реакция для Failed") {
        makeDuplicateProcessor()
    }
})
