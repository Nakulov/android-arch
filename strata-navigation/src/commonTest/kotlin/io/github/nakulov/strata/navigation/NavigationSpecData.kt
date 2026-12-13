package io.github.nakulov.strata.navigation

import io.github.nakulov.strata.navigation.tree.EntryContainer
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackEntry
import io.github.nakulov.strata.navigation.tree.TabStack

// Общие данные спек пакетов tree, command и screen: дерево «главная + вкладки», его записи и ключ маршрута.
const val HOME_ID = "home"
const val TABS_ID = "tabs"
const val FEED_ID = "feed"
const val ITEM_ID = "item"
const val PROFILE_ID = "profile"
const val ITEM_KEY = 7L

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

fun makeTabState(feedEntries: List<StackEntry>, activeTab: TestRoute): NavigationState {
    val tabs = StackEntry(
        id = TABS_ID,
        route = TestRoute.Tabs,
        container = EntryContainer(
            tabs = listOf(
                TabStack(tab = TestRoute.Feed, entries = feedEntries),
                TabStack(tab = TestRoute.Profile, entries = listOf(makeProfileEntry())),
            ),
            activeTab = activeTab,
        ),
    )
    return NavigationState(root = listOf(makeHomeEntry(), tabs))
}

fun makeTreeState(): NavigationState {
    return makeTabState(listOf(makeFeedEntry(), makeItemEntry()), TestRoute.Feed)
}

fun makeHomeOnlyState(): NavigationState {
    return NavigationState(root = listOf(makeHomeEntry()))
}
