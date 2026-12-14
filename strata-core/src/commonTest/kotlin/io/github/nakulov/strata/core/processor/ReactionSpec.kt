package io.github.nakulov.strata.core.processor

import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.strata.core.fixture.AMBIGUOUS_MESSAGE
import io.github.nakulov.strata.core.fixture.TestAction
import io.kotest.core.spec.style.BehaviorSpec

private const val NEWS_TEXT = "новость"

class ReactionSpec : BehaviorSpec({
    shouldReturnTest(expected = NEWS_TEXT) {
        Reaction.Out(news = NEWS_TEXT)
            .news
    }
    shouldReturnTest(expected = TestAction.Reload) {
        Reaction.Next(action = TestAction.Reload)
            .action
    }
    shouldThrowWithMessageTest<IllegalArgumentException>(message = AMBIGUOUS_MESSAGE) {
        Reaction.Next(action = TestAction.Ambiguous)
    }
})
