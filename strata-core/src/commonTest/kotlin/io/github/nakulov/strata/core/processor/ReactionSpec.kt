package io.github.nakulov.strata.core.processor

import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.strata.core.fixture.AMBIGUOUS_MESSAGE
import io.github.nakulov.strata.core.fixture.FIRST_ID
import io.github.nakulov.strata.core.fixture.TestAction
import io.github.nakulov.strata.core.fixture.TestNews
import io.kotest.core.spec.style.BehaviorSpec

class ReactionSpec : BehaviorSpec({
    shouldReturnTest(expected = TestNews(id = FIRST_ID)) {
        Reaction.Out(news = TestNews(id = FIRST_ID))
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
