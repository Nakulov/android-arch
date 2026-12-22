package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.HOME_ID
import io.github.nakulov.strata.navigation.ITEM_KEY
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.tree.StackEntry

const val EMPTY_NEW_STACK_MESSAGE = "NewStack без маршрутов: стек не бывает пустым"
const val OUTSIDE_REPLACED_MESSAGE =
    "Replace на чужую Activity: её запись кладёт только Push — над экраном, который ждёт ответ"
const val OUTSIDE_NEW_STACK_MESSAGE =
    "NewStack с чужой Activity: её запись кладёт только Push — над экраном, который ждёт ответ"

const val PUSH_ITEM_ID = "item"
const val PUSH_SECOND_ITEM_ID = "item-2"
const val PUSH_PICKER_ID = "picker"
const val PUSH_BOUNDARY_HOME = 0
const val PUSH_BOUNDARY_ITEM = 1

fun makePushItemRoute(): TestRoute {
    return TestRoute.Item(id = ITEM_KEY)
}

fun makePushHomeEntry(): StackEntry {
    return StackEntry(id = HOME_ID, route = TestRoute.Home)
}

fun makePushItemEntry(): StackEntry {
    return StackEntry(id = PUSH_ITEM_ID, route = makePushItemRoute())
}

fun makePushSecondItemEntry(): StackEntry {
    return StackEntry(id = PUSH_SECOND_ITEM_ID, route = makePushItemRoute())
}

fun makePushPickerEntry(): StackEntry {
    return StackEntry(id = PUSH_PICKER_ID, route = TestRoute.Picker)
}

fun makePushOpenedPickerEntry(): StackEntry {
    return StackEntry(
        id = PUSH_PICKER_ID,
        route = TestRoute.Picker,
        openerId = HOME_ID,
    )
}

fun makePushOpenedItemEntry(): StackEntry {
    return StackEntry(
        id = PUSH_ITEM_ID,
        route = makePushItemRoute(),
        openerId = HOME_ID,
    )
}

fun makePushOpenedSecondItemEntry(): StackEntry {
    return StackEntry(
        id = PUSH_SECOND_ITEM_ID,
        route = makePushItemRoute(),
        openerId = HOME_ID,
    )
}

fun makePushHomeItemOpenedPickerStack(): List<StackEntry> {
    return listOf(
        makePushHomeEntry(),
        makePushItemEntry(),
        makePushOpenedPickerEntry(),
    )
}

fun makePushHomeOpenedPickerStack(): List<StackEntry> {
    return listOf(makePushHomeEntry(), makePushOpenedPickerEntry())
}

fun makePushHomeOpenedSecondItemStack(): List<StackEntry> {
    return listOf(makePushHomeEntry(), makePushOpenedSecondItemEntry())
}

fun makePushHomeOpenedItemStack(): List<StackEntry> {
    return listOf(makePushHomeEntry(), makePushOpenedItemEntry())
}

fun makePushHomeItemPickerOpenedSecondItemStack(): List<StackEntry> {
    return listOf(
        makePushHomeEntry(),
        makePushItemEntry(),
        makePushPickerEntry(),
        makePushOpenedSecondItemEntry(),
    )
}

fun makePushHomePickerOpenedItemStack(): List<StackEntry> {
    return listOf(
        makePushHomeEntry(),
        makePushPickerEntry(),
        makePushOpenedItemEntry(),
    )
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

// Profile в спеке — чужая Activity.
fun makePushOutsideNewStack(): NavigationCommand.NewStack {
    return NavigationCommand.NewStack(routes = listOf(TestRoute.Home, TestRoute.Profile))
}
