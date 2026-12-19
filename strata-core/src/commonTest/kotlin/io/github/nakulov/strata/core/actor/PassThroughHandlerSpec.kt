package io.github.nakulov.strata.core.actor

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.core.fixture.FIRST_ID
import io.github.nakulov.strata.core.fixture.INITIAL_STATE
import io.github.nakulov.strata.core.fixture.TestAction
import io.kotest.core.spec.style.BehaviorSpec
import kotlinx.coroutines.flow.toList

class PassThroughHandlerSpec : BehaviorSpec({
    val handler = PassThroughHandler<TestAction.Load>()

    shouldReturnTest(
        expected = listOf(TestAction.Load(id = FIRST_ID)),
        options = TestOptions(name = "handle отдаёт само действие"),
    ) {
        handler.handle(TestAction.Load(id = FIRST_ID), INITIAL_STATE)
            .toList()
    }

    shouldReturnTest(expected = null, options = TestOptions(name = "onError не прячет ошибку")) {
        handler.onError(TestAction.Load(id = FIRST_ID), IllegalStateException(FAIL_MESSAGE))
    }
})
