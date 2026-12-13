package io.github.nakulov.strata.navigation.command

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowExactlyTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.TestRoute
import io.kotest.core.spec.style.BehaviorSpec

class TabReducerSpec : BehaviorSpec({
    val reducer = TabReducer()

    withGivens(
        nameFn = { case -> "вкладка: ${case.arg1}" },
        case(arg1 = TestRoute.Profile, arg2 = makeTabApplied(makeTabFeedEntries(), TestRoute.Profile)),
        case(arg1 = TestRoute.Feed, arg2 = makeTabApplied(makeTabFeedRootEntries(), TestRoute.Feed)),
    ) { tab, expected ->
        shouldReturnTest(expected) {
            reducer.selectTab(makeTabRootTarget(), tab)
        }
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = NOT_CONTAINER_MESSAGE) {
        reducer.selectTab(makeHomeOnlyRootTarget(), TestRoute.Feed)
    }
    shouldThrowExactlyTest<IllegalArgumentException> {
        reducer.selectTab(makeTabRootTarget(), TestRoute.Home)
    }
})
