package io.github.nakulov.strata.navigation.command

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowExactlyTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.TestRoute
import io.kotest.core.spec.style.BehaviorSpec

class StackReducerSpec : BehaviorSpec({
    val reducer = StackReducer()

    withGivens(
        nameFn = { case -> "стек: ${case.arg1}" },
        case(arg1 = TestRoute.Profile, arg2 = makeTabApplied(makeTabFeedEntries(), TestRoute.Profile)),
        case(arg1 = TestRoute.Feed, arg2 = makeTabApplied(makeTabFeedRootEntries(), TestRoute.Feed)),
    ) { stack, expected ->
        shouldReturnTest(expected) {
            reducer.selectStack(makeTabRootTarget(), stack)
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = NOT_CONTAINER_MESSAGE) {
        reducer.selectStack(makeHomeOnlyRootTarget(), TestRoute.Feed)
    }
    shouldThrowExactlyTest<IllegalArgumentException> {
        reducer.selectStack(makeTabRootTarget(), TestRoute.Home)
    }
})
