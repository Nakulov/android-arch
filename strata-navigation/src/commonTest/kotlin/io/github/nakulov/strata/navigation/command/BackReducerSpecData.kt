package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.tree.EntryContainer
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackAddress
import io.github.nakulov.strata.navigation.tree.StackEntry
import io.github.nakulov.strata.navigation.tree.StackTarget
import io.github.nakulov.strata.navigation.tree.TabStack

const val BACK_TABS_ID = "tabs"
const val BACK_FEED_ID = "feed"
const val BACK_ITEM_KEY = 7L
const val BACK_AT_ROOT_MESSAGE = "«Назад» на корне: снимать нечего — решает платформа"

fun makeBackHomeEntry(): StackEntry {
    return StackEntry(id = "home", route = TestRoute.Home)
}

fun makeBackFeedRootEntries(): List<StackEntry> {
    return listOf(StackEntry(id = BACK_FEED_ID, route = TestRoute.Feed))
}

fun makeBackFeedDeepEntries(): List<StackEntry> {
    return listOf(
        StackEntry(id = BACK_FEED_ID, route = TestRoute.Feed),
        StackEntry(id = "item", route = TestRoute.Item(id = BACK_ITEM_KEY)),
    )
}

fun makeBackState(feedEntries: List<StackEntry>, activeTab: TestRoute): NavigationState {
    val tabs = StackEntry(
        id = BACK_TABS_ID,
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
    return NavigationState(root = listOf(makeBackHomeEntry(), tabs))
}

fun makeBackDeepFeedState(): NavigationState {
    return makeBackState(makeBackFeedDeepEntries(), TestRoute.Feed)
}

fun makeBackProfileState(): NavigationState {
    return makeBackState(makeBackFeedRootEntries(), TestRoute.Profile)
}

fun makeBackFeedRootState(): NavigationState {
    return makeBackState(makeBackFeedRootEntries(), TestRoute.Feed)
}

fun makeBackHomeOnlyState(): NavigationState {
    return NavigationState(root = listOf(makeBackHomeEntry()))
}

internal fun makeBackFeedTarget(): StackTarget {
    return StackTarget(
        state = makeBackDeepFeedState(),
        address = StackAddress.Tab(containerId = BACK_TABS_ID, tab = TestRoute.Feed),
    )
}

internal fun makeBackRootTarget(): StackTarget {
    return StackTarget(state = makeBackFeedRootState(), address = StackAddress.Root)
}

internal fun makeBackPopped(): Reduction {
    return Reduction.Applied(state = makeBackHomeOnlyState())
}

internal fun makeBackStartTabApplied(): Reduction {
    return Reduction.Applied(state = makeBackFeedRootState())
}

internal fun makeBackAtRootRejected(): Reduction {
    return Reduction.Rejected(warning = BACK_AT_ROOT_MESSAGE)
}
