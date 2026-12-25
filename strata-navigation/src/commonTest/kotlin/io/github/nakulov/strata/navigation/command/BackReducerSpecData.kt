package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.TABS_ID
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.makeHomeOnlyState
import io.github.nakulov.strata.navigation.makeTabState
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackAddress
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

internal fun makeBackPopped(): Reduction {
    return Reduction.Applied(state = makeHomeOnlyState())
}

internal fun makeBackStartTabApplied(): Reduction {
    return Reduction.Applied(state = makeBackFeedRootState())
}
