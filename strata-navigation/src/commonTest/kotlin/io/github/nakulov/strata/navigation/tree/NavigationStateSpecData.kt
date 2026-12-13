package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.strata.navigation.TestRoute

const val HOME_ID = "home"
const val TABS_ID = "tabs"
const val FEED_ID = "feed"
const val ITEM_ID = "item"
const val PROFILE_ID = "profile"
const val MISSING_ID = "missing"
const val ITEM_KEY = 7L
const val EMPTY_ROOT_MESSAGE = "Корневой стек пуст: в дереве всегда есть экран"

fun makeHomeEntry(): StackEntry {
    return StackEntry(id = HOME_ID, route = TestRoute.Home)
}

fun makeFeedEntry(): StackEntry {
    return StackEntry(id = FEED_ID, route = TestRoute.Feed)
}

fun makeItemEntry(): StackEntry {
    return StackEntry(id = ITEM_ID, route = TestRoute.Item(id = ITEM_KEY))
}

fun makeProfileEntry(): StackEntry {
    return StackEntry(id = PROFILE_ID, route = TestRoute.Profile)
}

fun makeTabsEntry(feedEntries: List<StackEntry>): StackEntry {
    return StackEntry(
        id = TABS_ID,
        route = TestRoute.Tabs,
        container = EntryContainer(
            tabs = listOf(
                TabStack(tab = TestRoute.Feed, entries = feedEntries),
                TabStack(tab = TestRoute.Profile, entries = listOf(makeProfileEntry())),
            ),
            activeTab = TestRoute.Feed,
        ),
    )
}

fun makeTreeState(): NavigationState {
    return NavigationState(root = listOf(makeHomeEntry(), makeTabsEntry(listOf(makeFeedEntry(), makeItemEntry()))))
}

fun makeFeedRootState(): NavigationState {
    return NavigationState(root = listOf(makeHomeEntry(), makeTabsEntry(listOf(makeFeedEntry()))))
}

fun makeHomeOnlyState(): NavigationState {
    return NavigationState(root = listOf(makeHomeEntry()))
}

internal fun makeFeedAddress(): StackAddress {
    return StackAddress.Tab(containerId = TABS_ID, tab = TestRoute.Feed)
}

internal fun makeProfileAddress(): StackAddress {
    return StackAddress.Tab(containerId = TABS_ID, tab = TestRoute.Profile)
}

internal fun makeRootLocation(isTopmost: Boolean): EntryLocation {
    return EntryLocation(address = StackAddress.Root, isTopmost = isTopmost)
}

internal fun makeFeedLocation(isTopmost: Boolean): EntryLocation {
    return EntryLocation(address = makeFeedAddress(), isTopmost = isTopmost)
}

internal fun makeProfileLocation(): EntryLocation {
    return EntryLocation(address = makeProfileAddress(), isTopmost = true)
}

internal fun makeFeedTarget(): StackTarget {
    return StackTarget(state = makeTreeState(), address = makeFeedAddress())
}
