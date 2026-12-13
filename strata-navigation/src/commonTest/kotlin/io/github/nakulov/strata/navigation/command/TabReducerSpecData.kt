package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.tree.EntryContainer
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackAddress
import io.github.nakulov.strata.navigation.tree.StackEntry
import io.github.nakulov.strata.navigation.tree.StackTarget
import io.github.nakulov.strata.navigation.tree.TabStack

const val TAB_HOME_ID = "home"
const val TAB_FEED_ID = "feed"
const val TAB_ITEM_KEY = 7L
const val NOT_CONTAINER_MESSAGE =
    "SelectTab: на вершине стека не контейнер — вкладку выбирает контейнер или OnParent(SelectTab) из вкладки"

fun makeTabHomeEntry(): StackEntry {
    return StackEntry(id = TAB_HOME_ID, route = TestRoute.Home)
}

fun makeTabFeedEntries(): List<StackEntry> {
    return listOf(
        StackEntry(id = TAB_FEED_ID, route = TestRoute.Feed),
        StackEntry(id = "item", route = TestRoute.Item(id = TAB_ITEM_KEY)),
    )
}

fun makeTabFeedRootEntries(): List<StackEntry> {
    return listOf(StackEntry(id = TAB_FEED_ID, route = TestRoute.Feed))
}

fun makeTabState(feedEntries: List<StackEntry>, activeTab: TestRoute): NavigationState {
    val tabs = StackEntry(
        id = "tabs",
        route = TestRoute.Tabs,
        container = EntryContainer(
            tabs = listOf(
                TabStack(tab = TestRoute.Feed, entries = feedEntries),
                TabStack(
                    tab = TestRoute.Profile,
                    entries = listOf(StackEntry(id = "profile", route = TestRoute.Profile)),
                ),
            ),
            activeTab = activeTab,
        ),
    )
    return NavigationState(root = listOf(makeTabHomeEntry(), tabs))
}

internal fun makeTabRootTarget(): StackTarget {
    return StackTarget(state = makeTabState(makeTabFeedEntries(), TestRoute.Feed), address = StackAddress.Root)
}

internal fun makeTabApplied(feedEntries: List<StackEntry>, activeTab: TestRoute): Reduction {
    return Reduction.Applied(state = makeTabState(feedEntries, activeTab))
}

internal fun makeHomeOnlyTabTarget(): StackTarget {
    return StackTarget(state = NavigationState(root = listOf(makeTabHomeEntry())), address = StackAddress.Root)
}
