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
const val PICKER_ID = "picker"
const val INNER_TABS_ID = "inner-tabs"
const val INNER_FEED_ID = "inner-feed"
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

fun makePickerEntry(): StackEntry {
    return StackEntry(id = PICKER_ID, route = TestRoute.Picker)
}

fun makeTabState(feedEntries: List<StackEntry>, activeTab: TestRoute): NavigationState {
    return NavigationState(root = listOf(makeHomeEntry(), makeTabsEntry(feedEntries, activeTab)))
}

fun makeTreeState(): NavigationState {
    return makeTabState(listOf(makeFeedEntry(), makeItemEntry()), TestRoute.Feed)
}

fun makeTreeTabsEntry(): StackEntry {
    return makeTabsEntry(listOf(makeFeedEntry(), makeItemEntry()), TestRoute.Feed)
}

// Над записью-контейнером открыт экран корня: записи вкладок не на вершине.
fun makeCoveredTreeState(): NavigationState {
    val feedEntries = listOf(makeFeedEntry(), makeItemEntry())
    return NavigationState(
        root = listOf(
            makeHomeEntry(),
            makeTabsEntry(feedEntries, TestRoute.Feed),
            makePickerEntry(),
        ),
    )
}

fun makeHomeOnlyState(): NavigationState {
    return NavigationState(root = listOf(makeHomeEntry()))
}

// Во вкладке профиля — вложенный контейнер со своей вкладкой ленты.
fun makeNestedTreeState(): NavigationState {
    return NavigationState(root = listOf(makeHomeEntry(), makeNestedTabsEntry()))
}

fun makeNestedTabsEntry(): StackEntry {
    val profileEntries = listOf(makeProfileEntry(), makeInnerTabsEntry())
    return makeTabsEntry(listOf(makeFeedEntry(), makeItemEntry()), TestRoute.Feed, profileEntries)
}

fun makeInnerTabsEntry(): StackEntry {
    return StackEntry(
        id = INNER_TABS_ID,
        route = TestRoute.Tabs,
        container = EntryContainer(
            tabs = listOf(TabStack(tab = TestRoute.Feed, entries = listOf(makeInnerFeedEntry()))),
            activeTab = TestRoute.Feed,
        ),
    )
}

fun makeInnerFeedEntry(): StackEntry {
    return StackEntry(id = INNER_FEED_ID, route = TestRoute.Feed)
}

private fun makeTabsEntry(
    feedEntries: List<StackEntry>,
    activeTab: TestRoute,
    profileEntries: List<StackEntry> = listOf(makeProfileEntry()),
): StackEntry {
    return StackEntry(
        id = TABS_ID,
        route = TestRoute.Tabs,
        container = EntryContainer(
            tabs = listOf(
                TabStack(tab = TestRoute.Feed, entries = feedEntries),
                TabStack(tab = TestRoute.Profile, entries = profileEntries),
            ),
            activeTab = activeTab,
        ),
    )
}
