package io.github.nakulov.strata.core.processor

import io.github.nakulov.strata.core.fixture.FIRST_ID
import io.github.nakulov.strata.core.fixture.SECOND_ID
import io.github.nakulov.strata.core.fixture.TestAction
import io.github.nakulov.strata.core.fixture.TestEffect
import io.github.nakulov.strata.core.fixture.TestNews

fun makeOrderedCommandsProcessor(): ReactionProcessor<Int, TestEffect, TestAction, TestNews> {
    return object : ReactionProcessor<Int, TestEffect, TestAction, TestNews>() {

        init {
            on<TestEffect.Loaded> { loaded, state ->
                out(TestNews(id = loaded.id))
                next(TestAction.Reload)
                out(TestNews(id = state))
            }
        }
    }
}

fun makeNoCommandsProcessor(): ReactionProcessor<Int, TestEffect, TestAction, TestNews> {
    return object : ReactionProcessor<Int, TestEffect, TestAction, TestNews>() {

        init {
            on<TestEffect.Ignored> { _, _ ->
                // Ни одной команды: так выглядит реакция, условие которой не выполнено.
            }
        }
    }
}

fun makeParentAndChildProcessor(): ReactionProcessor<Int, TestEffect, TestAction, TestNews> {
    return object : ReactionProcessor<Int, TestEffect, TestAction, TestNews>() {

        init {
            on<TestEffect.Failed> { _, _ -> out(TestNews(id = FIRST_ID)) }
            on<TestEffect.Failed.Network> { _, _ -> out(TestNews(id = SECOND_ID)) }
        }
    }
}

fun makeChildAndParentProcessor(): ReactionProcessor<Int, TestEffect, TestAction, TestNews> {
    return object : ReactionProcessor<Int, TestEffect, TestAction, TestNews>() {

        init {
            on<TestEffect.Failed.Network> { _, _ -> out(TestNews(id = SECOND_ID)) }
            on<TestEffect.Failed> { _, _ -> out(TestNews(id = FIRST_ID)) }
        }
    }
}

fun makeAmbiguousNextProcessor(): ReactionProcessor<Int, TestEffect, TestAction, TestNews> {
    return object : ReactionProcessor<Int, TestEffect, TestAction, TestNews>() {

        init {
            on<TestEffect.Ignored> { _, _ -> next(TestAction.Ambiguous) }
        }
    }
}

fun makeDuplicateProcessor(): ReactionProcessor<Int, TestEffect, TestAction, TestNews> {
    return object : ReactionProcessor<Int, TestEffect, TestAction, TestNews>() {

        init {
            on<TestEffect.Failed> { _, _ -> out(TestNews(id = FIRST_ID)) }
            on<TestEffect.Failed> { _, _ -> out(TestNews(id = SECOND_ID)) }
        }
    }
}
