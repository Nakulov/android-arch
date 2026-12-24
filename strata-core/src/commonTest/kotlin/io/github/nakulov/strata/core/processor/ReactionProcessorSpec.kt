package io.github.nakulov.strata.core.processor

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.fixture.AMBIGUOUS_MESSAGE
import io.github.nakulov.strata.core.fixture.FIRST_ID
import io.github.nakulov.strata.core.fixture.INITIAL_STATE
import io.github.nakulov.strata.core.fixture.SECOND_ID
import io.github.nakulov.strata.core.fixture.TestAction
import io.github.nakulov.strata.core.fixture.TestEffect
import io.github.nakulov.strata.core.fixture.TestNews
import io.kotest.core.spec.style.BehaviorSpec

class ReactionProcessorSpec : BehaviorSpec({
    withGivens(
        nameFn = { case -> "${case.arg1}: ${case.arg3}" },
        case(
            arg1 = "порядок команд",
            arg2 = makeOrderedCommandsProcessor(),
            arg3 = TestEffect.Loaded(id = FIRST_ID),
            arg4 = INITIAL_STATE,
            arg5 = listOf(
                Reaction.Out(news = TestNews(id = FIRST_ID)),
                Reaction.Next(action = TestAction.Reload),
                Reaction.Out(news = TestNews(id = INITIAL_STATE)),
            ),
        ),
        case(
            arg1 = "реакция без команд",
            arg2 = makeNoCommandsProcessor(),
            arg3 = TestEffect.Ignored,
            arg4 = INITIAL_STATE,
            arg5 = emptyList(),
        ),
        case(
            arg1 = "Effect без on",
            arg2 = makeOrderedCommandsProcessor(),
            arg3 = TestEffect.Skipped,
            arg4 = INITIAL_STATE,
            arg5 = emptyList(),
        ),
        case(
            arg1 = "общий тип, затем наследник",
            arg2 = makeParentAndChildProcessor(),
            arg3 = TestEffect.Failed.Network,
            arg4 = INITIAL_STATE,
            arg5 = listOf(Reaction.Out(news = TestNews(id = FIRST_ID)), Reaction.Out(news = TestNews(id = SECOND_ID))),
        ),
        case(
            arg1 = "наследник, затем общий тип",
            arg2 = makeChildAndParentProcessor(),
            arg3 = TestEffect.Failed.Network,
            arg4 = INITIAL_STATE,
            arg5 = listOf(Reaction.Out(news = TestNews(id = SECOND_ID)), Reaction.Out(news = TestNews(id = FIRST_ID))),
        ),
    ) { _, processor, effect, state, expected ->
        shouldReturnTest(expected) {
            processor.process(state, effect)
        }
    }
    shouldThrowWithMessageTest<IllegalArgumentException>(message = AMBIGUOUS_MESSAGE) {
        makeAmbiguousNextProcessor().process(INITIAL_STATE, TestEffect.Ignored)
    }
    shouldThrowWithMessageTest<IllegalArgumentException>(message = "Вторая реакция для Failed") {
        makeDuplicateProcessor()
    }
})
