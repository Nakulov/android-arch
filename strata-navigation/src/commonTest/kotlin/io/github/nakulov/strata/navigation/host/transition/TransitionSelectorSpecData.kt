package io.github.nakulov.strata.navigation.host.transition

import io.github.nakulov.strata.navigation.FEED_ID
import io.github.nakulov.strata.navigation.HOME_ID
import io.github.nakulov.strata.navigation.INNER_FEED_ID
import io.github.nakulov.strata.navigation.ITEM_ID
import io.github.nakulov.strata.navigation.ITEM_KEY
import io.github.nakulov.strata.navigation.PICKER_ID
import io.github.nakulov.strata.navigation.PROFILE_ID
import io.github.nakulov.strata.navigation.TABS_ID
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.makeFeedEntry
import io.github.nakulov.strata.navigation.makeHomeEntry
import io.github.nakulov.strata.navigation.makeInnerFeedEntry
import io.github.nakulov.strata.navigation.makeItemEntry
import io.github.nakulov.strata.navigation.makePickerEntry
import io.github.nakulov.strata.navigation.makeProfileEntry
import io.github.nakulov.strata.navigation.screen.StrataTransitions
import io.github.nakulov.strata.navigation.tree.EntryContainer
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackEntry
import io.github.nakulov.strata.navigation.tree.TabStack
import io.mockk.mockk

const val SELECTOR_FLOW_ID = "flow"

// Моки различаются: у лямбд без захвата был бы один экземпляр на всех, и чужой переход сошёл бы за свой.
fun makeSelectorTransitions(): StrataTransitions {
    return StrataTransitions(
        forwardFunction = mockk(),
        backwardFunction = mockk(),
        predictiveBackFunction = mockk(),
    )
}

fun makeSelectorFlowRoute(): TestRoute {
    return TestRoute.Flow(itemId = ITEM_KEY)
}

fun makeSelectorItemRoute(): TestRoute {
    return TestRoute.Item(id = ITEM_KEY)
}

internal fun makeHomeSnapshot(): EntrySnapshot {
    return EntrySnapshot(state = NavigationState(root = listOf(makeHomeEntry())), entryId = HOME_ID)
}

internal fun makeItemSnapshot(): EntrySnapshot {
    return EntrySnapshot(state = NavigationState(root = listOf(makeHomeEntry(), makeItemEntry())), entryId = ITEM_ID)
}

// Поверх элемента открыт выбор на всё окно.
internal fun makePickerOverItemSnapshot(): EntrySnapshot {
    val root = listOf(
        makeHomeEntry(),
        makeItemEntry(),
        makePickerEntry(),
    )
    return EntrySnapshot(state = NavigationState(root = root), entryId = PICKER_ID)
}

// Выбор — на месте элемента.
internal fun makePickerInsteadSnapshot(): EntrySnapshot {
    return EntrySnapshot(
        state = NavigationState(root = listOf(makeHomeEntry(), makePickerEntry())),
        entryId = PICKER_ID,
    )
}

internal fun makePickerStackSnapshot(): EntrySnapshot {
    return EntrySnapshot(state = NavigationState(root = listOf(makePickerEntry())), entryId = PICKER_ID)
}

// Экран без своего перехода поверх главного.
internal fun makeProfileSnapshot(): EntrySnapshot {
    return EntrySnapshot(
        state = NavigationState(root = listOf(makeHomeEntry(), makeProfileEntry())),
        entryId = PROFILE_ID,
    )
}

internal fun makeFlowFirstStepSnapshot(): EntrySnapshot {
    val root = listOf(makeHomeEntry(), makeFlowEntry(listOf(makeInnerFeedEntry())))
    return EntrySnapshot(state = NavigationState(root = root), entryId = INNER_FEED_ID)
}

internal fun makeFlowSecondStepSnapshot(): EntrySnapshot {
    val root = listOf(makeHomeEntry(), makeFlowEntry(listOf(makeInnerFeedEntry(), makeItemEntry())))
    return EntrySnapshot(state = NavigationState(root = root), entryId = ITEM_ID)
}

// Активна лента, на фоновой вкладке профиля сверху элемент.
internal fun makeFeedTabSnapshot(): EntrySnapshot {
    return EntrySnapshot(
        state = makeTabsState(
            listOf(makeFeedEntry()),
            listOf(makeProfileEntry(), makeItemEntry()),
            TestRoute.Feed,
        ),
        entryId = FEED_ID,
    )
}

internal fun makeItemTabSnapshot(): EntrySnapshot {
    return EntrySnapshot(
        state = makeTabsState(
            listOf(makeFeedEntry()),
            listOf(makeProfileEntry(), makeItemEntry()),
            TestRoute.Profile,
        ),
        entryId = ITEM_ID,
    )
}

// На вкладке профиля элемент ещё не открыт.
internal fun makeFeedTabOnlySnapshot(): EntrySnapshot {
    return EntrySnapshot(
        state = makeTabsState(
            listOf(makeFeedEntry()),
            listOf(makeProfileEntry()),
            TestRoute.Feed,
        ),
        entryId = FEED_ID,
    )
}

// Мастер открыт внутри вкладки ленты.
internal fun makeFlowInTabSnapshot(): EntrySnapshot {
    return EntrySnapshot(
        state = makeTabsState(
            listOf(makeFeedEntry(), makeFlowEntry(listOf(makeInnerFeedEntry()))),
            listOf(makeProfileEntry()),
            TestRoute.Feed,
        ),
        entryId = INNER_FEED_ID,
    )
}

private fun makeFlowEntry(steps: List<StackEntry>): StackEntry {
    return StackEntry(
        id = SELECTOR_FLOW_ID,
        route = makeSelectorFlowRoute(),
        container = EntryContainer(
            tabs = listOf(TabStack(tab = TestRoute.Feed, entries = steps)),
            activeTab = TestRoute.Feed,
        ),
    )
}

private fun makeTabsState(
    feedEntries: List<StackEntry>,
    profileEntries: List<StackEntry>,
    activeTab: TestRoute,
): NavigationState {
    val tabsEntry = StackEntry(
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
    return NavigationState(root = listOf(tabsEntry))
}
