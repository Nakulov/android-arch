package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.HOME_ID
import io.github.nakulov.strata.navigation.ITEM_KEY
import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackEntry

const val POP_WITHOUT_TARGET_MESSAGE = "Pop без цели: в стеке одна запись — решает Router по CommandResult.NotExecuted"
const val POP_TO_WITHOUT_TARGET_MESSAGE = "PopTo без цели: записи этого класса в стеке нет"
const val POP_TO_EMPTY_STACK_MESSAGE = "PopTo с isInclusive снял бы весь стек"
const val RESULT_REPLACED_MESSAGE = "Новый результат заменил незабранный: экран под ним не получил прошлый"
const val POP_UNDECLARED_MESSAGE = "результат не объявлен"
const val RESULT_DROPPED_MESSAGE = "PopTo с результатом: цель уже на вершине — снимать нечего, результат не доставлен"

fun makePopPickedResult(): TestResult {
    return TestResult.Picked(id = ITEM_KEY)
}

fun makePopHomeEntry(): StackEntry {
    return StackEntry(id = HOME_ID, route = TestRoute.Home)
}

fun makePopHomeWithResultEntry(): StackEntry {
    return StackEntry(
        id = HOME_ID,
        route = TestRoute.Home,
        result = makePopPickedResult(),
    )
}

fun makePopItemEntry(): StackEntry {
    return StackEntry(id = "item", route = TestRoute.Item(id = ITEM_KEY))
}

fun makePopPickerEntry(): StackEntry {
    return StackEntry(id = "picker", route = TestRoute.Picker)
}

fun makePopHomeItemPickerStack(): List<StackEntry> {
    return listOf(
        makePopHomeEntry(),
        makePopItemEntry(),
        makePopPickerEntry(),
    )
}

fun makePopHomeStack(): List<StackEntry> {
    return listOf(makePopHomeEntry())
}

fun makePopHomeWithResultStack(): List<StackEntry> {
    return listOf(makePopHomeWithResultEntry())
}

fun makePopHomeItemStack(): List<StackEntry> {
    return listOf(makePopHomeEntry(), makePopItemEntry())
}

fun makePopHomePickerStack(): List<StackEntry> {
    return listOf(makePopHomeEntry(), makePopPickerEntry())
}

fun makePopHomeWithResultPickerStack(): List<StackEntry> {
    return listOf(makePopHomeWithResultEntry(), makePopPickerEntry())
}

fun makePopPickerHomeStack(): List<StackEntry> {
    return listOf(makePopPickerEntry(), makePopHomeEntry())
}

internal fun makePopReplacedApplied(): Reduction {
    return Reduction.Applied(
        state = NavigationState(root = makePopHomeWithResultStack()),
        warnings = listOf(RESULT_REPLACED_MESSAGE),
    )
}

internal fun makePopDroppedApplied(): Reduction {
    return Reduction.Applied(
        state = NavigationState(root = makePopHomeItemPickerStack()),
        warnings = listOf(RESULT_DROPPED_MESSAGE),
    )
}

fun makePopToPickerWithResult(): NavigationCommand.PopTo {
    return NavigationCommand.PopTo(routeClass = TestRoute.Picker::class, result = makePopPickedResult())
}
