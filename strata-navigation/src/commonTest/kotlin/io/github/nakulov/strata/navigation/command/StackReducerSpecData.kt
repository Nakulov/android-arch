package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.makeFeedEntry
import io.github.nakulov.strata.navigation.makeItemEntry
import io.github.nakulov.strata.navigation.makePickerEntry
import io.github.nakulov.strata.navigation.makeTabState
import io.github.nakulov.strata.navigation.makeTreeState
import io.github.nakulov.strata.navigation.tree.StackAddress
import io.github.nakulov.strata.navigation.tree.StackEntry
import io.github.nakulov.strata.navigation.tree.StackTarget

const val NOT_CONTAINER_MESSAGE =
    "SelectStack: на вершине стека не контейнер — стек выбирает контейнер или OnParent(SelectStack) из его экрана"
const val UNKNOWN_STACK_MESSAGE = "Стека нет в контейнере: Home"

fun makeTabFeedEntries(): List<StackEntry> {
    return listOf(makeFeedEntry(), makeItemEntry())
}

fun makeTabFeedRootEntries(): List<StackEntry> {
    return listOf(makeFeedEntry())
}

// Первый экран стека Feed заменён командой Replace: маршрут стека прежний, первая запись другая.
fun makeTabReplacedEntries(): List<StackEntry> {
    return listOf(makePickerEntry(), makeItemEntry())
}

fun makeTabReplacedRootEntries(): List<StackEntry> {
    return listOf(makePickerEntry())
}

internal fun makeTabRootTarget(): StackTarget {
    return StackTarget(state = makeTreeState(), address = StackAddress.Root)
}

internal fun makeTabReplacedTarget(activeStack: TestRoute): StackTarget {
    return StackTarget(state = makeTabState(makeTabReplacedEntries(), activeStack), address = StackAddress.Root)
}

internal fun makeTabApplied(feedEntries: List<StackEntry>, activeStack: TestRoute): Reduction {
    return Reduction.Applied(state = makeTabState(feedEntries, activeStack))
}
