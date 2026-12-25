package io.github.nakulov.strata.navigation.tree

import io.github.nakulov.strata.navigation.TABS_ID
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.makeFeedEntry
import io.github.nakulov.strata.navigation.makeTabState

const val MISSING_ID = "missing"
const val EMPTY_ROOT_MESSAGE = "Корневой стек пуст: в дереве всегда есть экран"
const val ENTRY_GONE_MESSAGE = "Записи нет в дереве: missing"

fun makeFeedRootState(): NavigationState {
    return makeTabState(listOf(makeFeedEntry()), TestRoute.Feed)
}

internal fun makeFeedAddress(): StackAddress {
    return StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Feed)
}

internal fun makeProfileAddress(): StackAddress {
    return StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Profile)
}

internal fun makeRootLocation(isTopmost: Boolean): EntryLocation {
    return EntryLocation(
        address = StackAddress.Root,
        isTopmost = isTopmost,
        isStackTopmost = true,
    )
}

internal fun makeFeedLocation(isTopmost: Boolean): EntryLocation {
    return EntryLocation(
        address = makeFeedAddress(),
        isTopmost = isTopmost,
        isStackTopmost = true,
    )
}

internal fun makeProfileLocation(): EntryLocation {
    return EntryLocation(
        address = makeProfileAddress(),
        isTopmost = true,
        isStackTopmost = true,
    )
}

// Над контейнером открыт экран корня: стек ленты закрыт целиком.
internal fun makeCoveredFeedLocation(): EntryLocation {
    return EntryLocation(
        address = makeFeedAddress(),
        isTopmost = false,
        isStackTopmost = false,
    )
}
