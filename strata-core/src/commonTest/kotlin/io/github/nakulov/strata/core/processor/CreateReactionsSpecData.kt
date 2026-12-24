package io.github.nakulov.strata.core.processor

import io.github.nakulov.strata.core.fixture.FIRST_ID
import io.github.nakulov.strata.core.fixture.SECOND_ID
import io.github.nakulov.strata.core.fixture.TestAction
import io.github.nakulov.strata.core.fixture.TestEffect
import io.github.nakulov.strata.core.fixture.TestNews

fun makeLoadedReactions(): ReactionProcessor<Int, TestEffect, TestAction, TestNews> {
    return createReactions {
        on<TestEffect.Loaded> { loaded, _ -> out(TestNews(id = loaded.id)) }
    }
}

fun makeDuplicateReactions(): ReactionProcessor<Int, TestEffect, TestAction, TestNews> {
    return createReactions {
        on<TestEffect.Loaded> { _, _ -> out(TestNews(id = FIRST_ID)) }
        on<TestEffect.Loaded> { _, _ -> out(TestNews(id = SECOND_ID)) }
    }
}
