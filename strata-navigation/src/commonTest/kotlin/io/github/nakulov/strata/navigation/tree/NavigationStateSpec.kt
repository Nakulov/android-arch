package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowExactlyTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.TestRoute
import io.kotest.core.spec.style.BehaviorSpec

class NavigationStateSpec : BehaviorSpec({
    val state = makeTreeState()

    withGivens(
        nameFn = { case -> "запись: ${case.arg1}" },
        case(arg1 = ITEM_ID, arg2 = makeItemEntry()),
        case(arg1 = MISSING_ID, arg2 = null),
    ) { entryId, expected ->
        shouldReturnTest(expected) {
            state.findEntry(entryId)
        }
    }
    withGivens(
        nameFn = { case -> "место записи: ${case.arg1}" },
        case(arg1 = HOME_ID, arg2 = makeRootLocation(isTopmost = false)),
        case(arg1 = TABS_ID, arg2 = makeRootLocation(isTopmost = true)),
        case(arg1 = FEED_ID, arg2 = makeFeedLocation(isTopmost = false)),
        case(arg1 = ITEM_ID, arg2 = makeFeedLocation(isTopmost = true)),
        case(arg1 = PROFILE_ID, arg2 = makeProfileLocation()),
        case(arg1 = MISSING_ID, arg2 = null),
    ) { entryId, expected ->
        shouldReturnTest(expected) {
            state.findLocation(entryId)
        }
    }
    withGivens(
        nameFn = { case -> "уровень выше: ${case.arg1}" },
        case(arg1 = StackAddress.Root, arg2 = null),
        case(arg1 = makeFeedAddress(), arg2 = StackAddress.Root),
    ) { address, expected ->
        shouldReturnTest(expected) {
            state.findParentAddress(address)
        }
    }
    shouldReturnTest(expected = listOf(makeProfileEntry())) {
        state.getStack(makeProfileAddress())
    }
    shouldReturnTest(expected = makeFeedRootState()) {
        state.withStack(makeFeedAddress(), listOf(makeFeedEntry()))
    }
    shouldReturnTest(expected = makeHomeOnlyState()) {
        state.withStack(StackAddress.Root, listOf(makeHomeEntry()))
    }
    shouldReturnTest(expected = listOf(StackAddress.Root, makeFeedAddress())) {
        state.findActivePath()
    }
    shouldReturnTest(expected = listOf(makeHomeEntry(), makeFeedEntry(), makeItemEntry())) {
        state.getVisibleEntries()
    }
    shouldReturnTest(expected = listOf(makeFeedEntry(), makeItemEntry())) {
        makeFeedTarget().entries
    }
    shouldReturnTest(expected = makeFeedRootState()) {
        makeFeedTarget().withEntries(listOf(makeFeedEntry()))
    }
    shouldThrowWithMessageTest<IllegalArgumentException>(message = EMPTY_ROOT_MESSAGE) {
        NavigationState(root = emptyList())
    }
    shouldThrowExactlyTest<IllegalStateException> {
        state.getStack(StackAddress.Tab(containerId = MISSING_ID, tab = TestRoute.Feed))
    }
    shouldThrowExactlyTest<IllegalArgumentException> {
        state.getStack(StackAddress.Tab(containerId = TABS_ID, tab = TestRoute.Home))
    }
})
