package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.HOME_ID
import io.github.nakulov.strata.navigation.ITEM_KEY
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.tree.StackEntry

const val EMPTY_NEW_STACK_MESSAGE = "NewStack без маршрутов: стек не бывает пустым"

fun makePushItemRoute(): TestRoute {
    return TestRoute.Item(id = ITEM_KEY)
}

fun makePushHomeEntry(): StackEntry {
    return StackEntry(id = HOME_ID, route = TestRoute.Home)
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

fun makePushHomeItemStack(): List<StackEntry> {
    return listOf(makePushHomeEntry(), makePushItemEntry())
}

fun makePushHomePickerStack(): List<StackEntry> {
    return listOf(makePushHomeEntry(), makePushPickerEntry())
}

fun makePushHomeItemPickerStack(): List<StackEntry> {
    return listOf(
        makePushHomeEntry(),
        makePushItemEntry(),
        makePushPickerEntry(),
    )
}

fun makePushHomeItemSecondItemStack(): List<StackEntry> {
    return listOf(
        makePushHomeEntry(),
        makePushItemEntry(),
        makePushSecondItemEntry(),
    )
}

fun makePushHomePickerItemStack(): List<StackEntry> {
    return listOf(
        makePushHomeEntry(),
        makePushPickerEntry(),
        makePushItemEntry(),
    )
}

fun makePushHomePickerNewStack(): NavigationCommand.NewStack {
    return NavigationCommand.NewStack(routes = listOf(TestRoute.Home, TestRoute.Picker))
}

fun makePushEmptyNewStack(): NavigationCommand.NewStack {
    return NavigationCommand.NewStack(routes = emptyList())
}
