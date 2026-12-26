package io.github.nakulov.strata.navigation.command

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.TestRoute
import io.kotest.core.spec.style.BehaviorSpec

class StackReducerSpec : BehaviorSpec({
    val reducer = StackReducer()

    withGivens(
        nameFn = { case -> "стек ${case.arg3}: ${case.arg1}" },
        case(
            arg1 = "другой",
            arg2 = makeTabRootTarget(),
            arg3 = TestRoute.Profile,
            arg4 = makeTabApplied(makeTabFeedEntries(), TestRoute.Profile),
        ),
        case(
            arg1 = "уже активен",
            arg2 = makeTabRootTarget(),
            arg3 = TestRoute.Feed,
            arg4 = makeTabApplied(makeTabFeedRootEntries(), TestRoute.Feed),
        ),
        case(
            arg1 = "другой, первый экран заменён",
            arg2 = makeTabReplacedTarget(activeStack = TestRoute.Profile),
            arg3 = TestRoute.Feed,
            arg4 = makeTabApplied(makeTabReplacedEntries(), TestRoute.Feed),
        ),
        case(
            arg1 = "уже активен, первый экран заменён",
            arg2 = makeTabReplacedTarget(activeStack = TestRoute.Feed),
            arg3 = TestRoute.Feed,
            arg4 = makeTabApplied(makeTabReplacedRootEntries(), TestRoute.Feed),
        ),
    ) { name, target, stack, expected ->
        shouldReturnTest(expected, options = TestOptions(name)) {
            reducer.selectStack(target, stack)
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = NOT_CONTAINER_MESSAGE) {
        reducer.selectStack(makeHomeOnlyRootTarget(), TestRoute.Feed)
    }
    shouldThrowWithMessageTest<IllegalArgumentException>(message = UNKNOWN_STACK_MESSAGE) {
        reducer.selectStack(makeTabRootTarget(), TestRoute.Home)
    }
})
