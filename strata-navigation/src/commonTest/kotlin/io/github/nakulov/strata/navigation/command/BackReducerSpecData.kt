package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.INNER_TABS_ID
import io.github.nakulov.strata.navigation.ITEM_KEY
import io.github.nakulov.strata.navigation.TABS_ID
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.makeHomeEntry
import io.github.nakulov.strata.navigation.makeHomeOnlyState
import io.github.nakulov.strata.navigation.makeInnerFeedEntry
import io.github.nakulov.strata.navigation.makeItemEntry
import io.github.nakulov.strata.navigation.makePickerEntry
import io.github.nakulov.strata.navigation.makeProfileEntry
import io.github.nakulov.strata.navigation.makeTabState
import io.github.nakulov.strata.navigation.makeTabsEntry
import io.github.nakulov.strata.navigation.tree.ContainerStack
import io.github.nakulov.strata.navigation.tree.EntryContainer
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackAddress
import io.github.nakulov.strata.navigation.tree.StackEntry
import io.github.nakulov.strata.navigation.tree.StackTarget

const val BACK_AT_ROOT_MESSAGE = "«Назад» на корне: снимать нечего — решает платформа"

fun makeBackDeepFeedState(): NavigationState {
    return makeTabState(makeTabFeedEntries(), TestRoute.Feed)
}

fun makeBackProfileState(): NavigationState {
    return makeTabState(makeTabFeedRootEntries(), TestRoute.Profile)
}

fun makeBackFeedRootState(): NavigationState {
    return makeTabState(makeTabFeedRootEntries(), TestRoute.Feed)
}

internal fun makeBackFeedTarget(): StackTarget {
    return StackTarget(
        state = makeBackDeepFeedState(),
        address = StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Feed),
    )
}

internal fun makeBackRootTarget(): StackTarget {
    return StackTarget(state = makeBackFeedRootState(), address = StackAddress.Root)
}

fun makeBackDeepProfileState(): NavigationState {
    val profileEntries = listOf(makeProfileEntry(), makeItemEntry())
    val tabs = makeTabsEntry(
        makeTabFeedRootEntries(),
        TestRoute.Profile,
        profileEntries,
    )
    return NavigationState(root = listOf(makeHomeEntry(), tabs))
}

fun makeBackOnlyTabsState(): NavigationState {
    return NavigationState(root = listOf(makeTabsEntry(makeTabFeedRootEntries(), TestRoute.Profile)))
}

internal fun makeBackProfileRootTarget(): StackTarget {
    return StackTarget(state = makeBackProfileState(), address = StackAddress.Root)
}

internal fun makeBackDeepProfileTarget(): StackTarget {
    return StackTarget(
        state = makeBackDeepProfileState(),
        address = StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Profile),
    )
}

// Во втором стеке внешнего контейнера один экран — вложенный контейнер, и в нём активен второй стек.
fun makeBackNestedState(): NavigationState {
    return makeBackNested(outerStack = TestRoute.Profile, innerStack = TestRoute.Picker)
}

internal fun makeBackNestedStartApplied(): Reduction {
    return Reduction.Applied(state = makeBackNested(outerStack = TestRoute.Feed, innerStack = TestRoute.Picker))
}

internal fun makeBackNestedInnerApplied(): Reduction {
    return Reduction.Applied(state = makeBackNested(outerStack = TestRoute.Profile, innerStack = TestRoute.Home))
}

internal fun makeBackNestedOuterTarget(): StackTarget {
    return StackTarget(state = makeBackNestedState(), address = StackAddress.Root)
}

fun makeBackInnerRoute(): TestRoute {
    return TestRoute.Flow(itemId = ITEM_KEY)
}

private fun makeBackNested(outerStack: TestRoute, innerStack: TestRoute): NavigationState {
    val inner = StackEntry(
        id = INNER_TABS_ID,
        route = makeBackInnerRoute(),
        container = EntryContainer(
            stacks = listOf(
                ContainerStack(startRoute = TestRoute.Home, entries = listOf(makeInnerFeedEntry())),
                ContainerStack(startRoute = TestRoute.Picker, entries = listOf(makePickerEntry())),
            ),
            activeStack = innerStack,
        ),
    )
    val outer = makeTabsEntry(
        makeTabFeedRootEntries(),
        outerStack,
        listOf(inner),
    )
    return NavigationState(root = listOf(makeHomeEntry(), outer))
}

internal fun makeBackPopped(): Reduction {
    return Reduction.Applied(state = makeHomeOnlyState())
}

internal fun makeBackStartTabApplied(): Reduction {
    return Reduction.Applied(state = makeBackFeedRootState())
}
