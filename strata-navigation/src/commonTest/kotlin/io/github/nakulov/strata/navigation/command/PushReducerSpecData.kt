package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackAddress
import io.github.nakulov.strata.navigation.tree.StackEntry
import io.github.nakulov.strata.navigation.tree.StackTarget

const val PUSH_ITEM_KEY = 7L
const val EMPTY_NEW_STACK_MESSAGE = "NewStack без маршрутов: стек не бывает пустым"

fun makePushItemRoute(): TestRoute {
    return TestRoute.Item(id = PUSH_ITEM_KEY)
}

fun makePushHomeEntry(): StackEntry {
    return StackEntry(id = "home", route = TestRoute.Home)
}

fun makePushItemEntry(): StackEntry {
    return StackEntry(id = "item", route = makePushItemRoute())
}

fun makePushSecondItemEntry(): StackEntry {
    return StackEntry(id = "item-2", route = makePushItemRoute())
}

fun makePushPickerEntry(): StackEntry {
    return StackEntry(id = "picker", route = TestRoute.Picker)
}

fun makeHomeItemStack(): List<StackEntry> {
    return listOf(makePushHomeEntry(), makePushItemEntry())
}

fun makeHomePickerStack(): List<StackEntry> {
    return listOf(makePushHomeEntry(), makePushPickerEntry())
}

fun makeHomeItemPickerStack(): List<StackEntry> {
    return listOf(
        makePushHomeEntry(),
        makePushItemEntry(),
        makePushPickerEntry(),
    )
}

fun makeHomeItemSecondItemStack(): List<StackEntry> {
    return listOf(
        makePushHomeEntry(),
        makePushItemEntry(),
        makePushSecondItemEntry(),
    )
}

fun makeHomePickerItemStack(): List<StackEntry> {
    return listOf(
        makePushHomeEntry(),
        makePushPickerEntry(),
        makePushItemEntry(),
    )
}

internal fun makePushTarget(entries: List<StackEntry>): StackTarget {
    return StackTarget(state = NavigationState(root = entries), address = StackAddress.Root)
}

internal fun makePushApplied(entries: List<StackEntry>): Reduction {
    return Reduction.Applied(state = NavigationState(root = entries))
}

fun makeHomePickerNewStack(): NavigationCommand.NewStack {
    return NavigationCommand.NewStack(routes = listOf(TestRoute.Home, TestRoute.Picker))
}

fun makeEmptyNewStack(): NavigationCommand.NewStack {
    return NavigationCommand.NewStack(routes = emptyList())
}
