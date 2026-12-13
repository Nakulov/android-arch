package io.github.nakulov.strata.navigation.command

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.makeHomeOnlyState
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.every
import io.mockk.mockk

class BackReducerSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val popReducer = mockk<PopReducer> {
        every { pop(makeBackFeedTarget(), result = null) } returns makeBackPopped()
        every { pop(makeBackRootTarget(), result = null) } returns makeBackPopped()
    }
    val reducer = BackReducer(popReducer)

    withGivens(
        nameFn = { case -> "Назад: ${case.arg1}" },
        case(arg1 = makeBackDeepFeedState(), arg2 = makeBackPopped()),
        case(arg1 = makeBackProfileState(), arg2 = makeBackStartTabApplied()),
        case(arg1 = makeBackFeedRootState(), arg2 = makeBackPopped()),
        case(arg1 = makeHomeOnlyState(), arg2 = makeRejected(BACK_AT_ROOT_MESSAGE)),
    ) { state, expected ->
        shouldReturnTest(expected) {
            reducer.back(state)
        }
    }
})
