package io.github.nakulov.strata.sample.windows.handler

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.core.action.Action
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.mockk
import kotlinx.coroutines.flow.toList

class PassThroughHandlerSpec : BehaviorSpec({
    val action = mockk<Action>()
    val handler = PassThroughHandler<Action>()

    shouldReturnTest(expected = listOf(action), options = TestOptions(name = "handle отдаёт само действие")) {
        handler.handle(action = action, state = Unit)
            .toList()
    }

    shouldReturnTest(expected = null, options = TestOptions(name = "onError не прячет ошибку")) {
        handler.onError(action = action, error = IllegalStateException(/* message = */ "сбой"))
    }
})
