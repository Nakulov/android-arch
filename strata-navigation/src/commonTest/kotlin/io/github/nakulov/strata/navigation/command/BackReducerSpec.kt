package io.github.nakulov.strata.navigation.command

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class BackReducerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val popReducer = mockk<PopReducer>()
    val reducer = BackReducer(popReducer)

    shouldReturnTest(
        expected = makeBackPopped(),
        options = TestOptions(name = "глубокий стек вкладки — Pop в нём"),
    ) {
        every { popReducer.pop(makeBackFeedTarget(), result = null) } returns makeBackPopped()
        reducer.back(makeBackDeepFeedState())
    }
    shouldReturnTest(
        expected = makeBackStartTabApplied(),
        options = TestOptions(name = "корень нестартовой вкладки"),
    ) {
        reducer.back(makeBackProfileState())
    }
    shouldReturnTest(
        expected = makeBackPopped(),
        options = TestOptions(name = "корень стартовой вкладки — уровень выше"),
    ) {
        every { popReducer.pop(makeBackRootTarget(), result = null) } returns makeBackPopped()
        reducer.back(makeBackFeedRootState())
    }
    shouldReturnTest(expected = makeBackAtRootRejected()) {
        reducer.back(makeBackHomeOnlyState())
    }
})
