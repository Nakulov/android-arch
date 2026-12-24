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
        nameFn = { case -> "${case.arg2}, состояние ${case.arg3}" },
        case(
            arg1 = makeOrderedCommandsProcessor(),
            arg2 = TestEffect.Loaded(id = FIRST_ID),
            arg3 = INITIAL_STATE,
            arg4 = listOf(
                Reaction.Out(news = TestNews(id = FIRST_ID)),
                Reaction.Out(news = TestNews(id = INITIAL_STATE)),
                Reaction.Next(action = TestAction.Reload),
            ),
        ),
        case(
            arg1 = makeNoCommandsProcessor(),
            arg2 = TestEffect.Ignored,
            arg3 = INITIAL_STATE,
            arg4 = emptyList(),
        ),
        case(
            arg1 = makeOrderedCommandsProcessor(),
            arg2 = TestEffect.Skipped,
            arg3 = INITIAL_STATE,
            arg4 = emptyList(),
        ),
        case(
            arg1 = makeParentAndChildProcessor(),
            arg2 = TestEffect.Failed.Network,
            arg3 = INITIAL_STATE,
            arg4 = listOf(Reaction.Out(news = TestNews(id = FIRST_ID)), Reaction.Out(news = TestNews(id = SECOND_ID))),
        ),
    ) { processor, effect, state, expected ->
        shouldReturnTest(expected) {
            processor.process(state, effect)
        }
    }
    shouldThrowWithMessageTest<IllegalArgumentException>(message = "Вторая реакция для Failed") {
        makeDuplicateProcessor()
    }
})
