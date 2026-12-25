package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowExactlyTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.navigation.FEED_ID
import io.github.nakulov.strata.navigation.HOME_ID
import io.github.nakulov.strata.navigation.INNER_FEED_ID
import io.github.nakulov.strata.navigation.ITEM_ID
import io.github.nakulov.strata.navigation.ITEM_KEY
import io.github.nakulov.strata.navigation.PROFILE_ID
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.TABS_ID
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.makeCoveredTreeState
import io.github.nakulov.strata.navigation.makeFeedEntry
import io.github.nakulov.strata.navigation.makeHomeEntry
import io.github.nakulov.strata.navigation.makeHomeOnlyState
import io.github.nakulov.strata.navigation.makeInnerFeedEntry
import io.github.nakulov.strata.navigation.makeInnerTabsEntry
import io.github.nakulov.strata.navigation.makeItemEntry
import io.github.nakulov.strata.navigation.makeNestedTabsEntry
import io.github.nakulov.strata.navigation.makeNestedTreeState
import io.github.nakulov.strata.navigation.makeProfileEntry
import io.github.nakulov.strata.navigation.makeTreeState
import io.github.nakulov.strata.navigation.makeTreeTabsEntry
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
    shouldReturnTest(
        expected = makeCoveredFeedLocation(),
        options = TestOptions(name = "запись вкладки под экраном корня — не на вершине, и её стек — тоже"),
    ) {
        makeCoveredTreeState().findLocation(ITEM_ID)
    }
    shouldThrowWithMessageTest<IllegalStateException>(message = ENTRY_GONE_MESSAGE) {
        state.requireAddress(MISSING_ID)
    }
    withGivens(
        nameFn = { case -> "маршруты над записью: ${case.arg1}" },
        case(arg1 = HOME_ID, arg2 = listOf<Route>(TestRoute.Tabs, TestRoute.Picker)),
        case(arg1 = FEED_ID, arg2 = listOf<Route>(TestRoute.Item(id = ITEM_KEY))),
        case(arg1 = ITEM_ID, arg2 = emptyList<Route>()),
    ) { entryId, expected ->
        shouldReturnTest(expected) {
            makeCoveredTreeState().getRoutesAbove(entryId)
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
    withGivens(
        nameFn = { case -> "замена стека: ${case.arg1}" },
        case(arg1 = makeFeedAddress(), arg2 = listOf(makeFeedEntry()), arg3 = makeFeedRootState()),
        case(arg1 = StackAddress.Root, arg2 = listOf(makeHomeEntry()), arg3 = makeHomeOnlyState()),
    ) { address, entries, expected ->
        shouldReturnTest(expected) {
            state.withStack(address, entries)
        }
    }
    shouldReturnTest(expected = listOf(StackAddress.Root, makeFeedAddress())) {
        state.findActivePath()
    }
    shouldReturnTest(expected = listOf(makeHomeEntry(), makeFeedEntry(), makeItemEntry())) {
        state.getVisibleEntries()
    }
    shouldReturnTest(
        expected = listOf(
            makeHomeEntry(),
            makeTreeTabsEntry(),
            makeFeedEntry(),
            makeItemEntry(),
            makeProfileEntry(),
        ),
    ) {
        state.getAllEntries()
    }
    shouldReturnTest(
        expected = listOf(
            makeHomeEntry(),
            makeNestedTabsEntry(),
            makeFeedEntry(),
            makeItemEntry(),
            makeProfileEntry(),
            makeInnerTabsEntry(),
            makeInnerFeedEntry(),
        ),
        options = TestOptions(name = "все записи — и вложенного контейнера"),
    ) {
        makeNestedTreeState().getAllEntries()
    }
    withGivens(
        nameFn = { case -> "путь контейнеров: ${case.arg1}" },
        case(arg1 = HOME_ID, arg2 = emptyList<StackEntry>()),
        case(arg1 = TABS_ID, arg2 = emptyList<StackEntry>()),
        case(arg1 = ITEM_ID, arg2 = listOf(makeTreeTabsEntry())),
        case(arg1 = MISSING_ID, arg2 = emptyList<StackEntry>()),
    ) { entryId, expected ->
        shouldReturnTest(expected) {
            state.getContainerPath(entryId)
        }
    }
    shouldReturnTest(
        expected = listOf(makeNestedTabsEntry(), makeInnerTabsEntry()),
        options = TestOptions(name = "путь контейнеров — от внешнего к вложенному"),
    ) {
        makeNestedTreeState().getContainerPath(INNER_FEED_ID)
    }
    shouldThrowWithMessageTest<IllegalArgumentException>(message = EMPTY_ROOT_MESSAGE) {
        NavigationState(root = emptyList())
    }
    shouldThrowExactlyTest<IllegalStateException> {
        state.getStack(StackAddress.Container(containerId = MISSING_ID, startRoute = TestRoute.Feed))
    }
    shouldThrowExactlyTest<IllegalArgumentException> {
        state.getStack(StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Home))
    }
})
