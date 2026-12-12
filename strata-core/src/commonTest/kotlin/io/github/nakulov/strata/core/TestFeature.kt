package io.github.nakulov.strata.core

class TestFeature(
    actor: Actor<TestAction, Int, Int>,
    preProcessor: PreProcessor<Int, Int, TestAction, Int>? = null,
    postProcessor: PostProcessor<Int, Int, TestAction, Int>? = null,
    saver: Saver<Int, *>? = null,
) : Feature<TestAction, Int, Int, Int>(
    initialState = INITIAL_STATE,
    actor = actor,
    reducer = { _, effect -> effect },
    preProcessor = preProcessor,
    postProcessor = postProcessor,
    saver = saver,
)
