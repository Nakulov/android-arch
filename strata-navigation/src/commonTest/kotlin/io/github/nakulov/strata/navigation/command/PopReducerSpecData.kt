package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.FEED_ID
import io.github.nakulov.strata.navigation.HOME_ID
import io.github.nakulov.strata.navigation.ITEM_KEY
import io.github.nakulov.strata.navigation.TABS_ID
import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.tree.ContainerStack
import io.github.nakulov.strata.navigation.tree.EntryContainer
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackAddress
import io.github.nakulov.strata.navigation.tree.StackEntry
import io.github.nakulov.strata.navigation.tree.StackTarget

const val POP_WITHOUT_TARGET_MESSAGE = "Pop без цели: в стеке одна запись — решает Router по CommandResult.NotExecuted"
const val POP_TO_WITHOUT_TARGET_MESSAGE = "PopTo без цели: записи этого класса в стеке нет"
const val POP_TO_EMPTY_STACK_MESSAGE = "PopTo с isInclusive снял бы весь стек"
const val RESULT_REPLACED_MESSAGE = "Новый результат заменил незабранный: экран под ним не получил прошлый"
const val POP_UNDECLARED_MESSAGE = "результат не объявлен"
const val RESULT_DROPPED_MESSAGE = "PopTo с результатом: цель уже на вершине — снимать нечего, результат не доставлен"
const val RESULT_OPENER_GONE_MESSAGE =
    "Результат экрана, открытого OnTop: открывшего нет в дереве — результат не доставлен"
const val POP_GONE_OPENER_ID = "missing"
const val POP_PICKER_ID = "picker"
const val POP_ITEM_ID = "item"
const val POP_SECOND_ITEM_ID = "item-2"
const val POP_CLOSED_INDEX = 1
const val HOST_RESULT_REPLACED_MESSAGE =
    "Новый результат заменил незабранный: Router Activity или окна не получил прошлый"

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
    return StackEntry(id = POP_ITEM_ID, route = TestRoute.Item(id = ITEM_KEY))
}

fun makePopPickerEntry(): StackEntry {
    return StackEntry(id = POP_PICKER_ID, route = TestRoute.Picker)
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

fun makePopOpenedPickerEntry(openerId: String): StackEntry {
    return StackEntry(
        id = POP_PICKER_ID,
        route = TestRoute.Picker,
        openerId = openerId,
    )
}

fun makePopSecondItemEntry(): StackEntry {
    return StackEntry(id = POP_SECOND_ITEM_ID, route = TestRoute.Item(id = ITEM_KEY))
}

fun makePopHomeItemOpenedPickerStack(): List<StackEntry> {
    return listOf(
        makePopHomeEntry(),
        makePopItemEntry(),
        makePopOpenedPickerEntry(openerId = HOME_ID),
    )
}

fun makePopHomeItemOpenedPickerSecondItemStack(): List<StackEntry> {
    return listOf(
        makePopHomeEntry(),
        makePopItemEntry(),
        makePopOpenedPickerEntry(openerId = HOME_ID),
        makePopSecondItemEntry(),
    )
}

fun makePopHomeWithResultItemStack(): List<StackEntry> {
    return listOf(makePopHomeWithResultEntry(), makePopItemEntry())
}

fun makePopHomeGoneOpenerPickerStack(): List<StackEntry> {
    return listOf(makePopHomeEntry(), makePopOpenedPickerEntry(openerId = POP_GONE_OPENER_ID))
}

fun makePopHomeWithResultItemOpenedPickerStack(): List<StackEntry> {
    return listOf(
        makePopHomeWithResultEntry(),
        makePopItemEntry(),
        makePopOpenedPickerEntry(openerId = HOME_ID),
    )
}

internal fun makePopOpenerReplacedApplied(): Reduction {
    return Reduction.Applied(
        state = NavigationState(root = makePopHomeWithResultItemStack()),
        warnings = listOf(RESULT_REPLACED_MESSAGE),
    )
}

internal fun makePopOpenerGoneApplied(): Reduction {
    return Reduction.Applied(
        state = NavigationState(root = makePopHomeStack()),
        warnings = listOf(RESULT_OPENER_GONE_MESSAGE),
    )
}

// Лента во вкладке открыла выбор на всё окно: OnTop(stack = Root), выбор — в корне над вкладками.
fun makePopTabsOpenedPickerStack(): List<StackEntry> {
    return listOf(makePopTabsEntry(makePopFeedEntry(result = null)), makePopOpenedPickerEntry(openerId = FEED_ID))
}

fun makePopTabsWithResultStack(): List<StackEntry> {
    return listOf(makePopTabsEntry(makePopFeedEntry(result = makePopPickedResult())))
}

// Выбор открыт командой держателя: его результат ждёт хоста, а не экрана под ним.
fun makePopHostPickerStack(): List<StackEntry> {
    return listOf(makePopHomeEntry(), makePopOpenedPickerEntry(openerId = PopReducer.HOST_OPENER_ID))
}

internal fun makePopHostPickerTarget(): StackTarget {
    return makeRootTarget(makePopHostPickerStack())
}

internal fun makePopHostWaitingTarget(): StackTarget {
    return StackTarget(
        state = NavigationState(root = makePopHostPickerStack(), hostResult = makePopPickedResult()),
        address = StackAddress.Root,
    )
}

internal fun makePopHostDeliveredApplied(): Reduction {
    return Reduction.Applied(state = NavigationState(root = makePopHomeStack(), hostResult = makePopPickedResult()))
}

internal fun makePopHostReplacedApplied(): Reduction {
    return Reduction.Applied(
        state = NavigationState(root = makePopHomeStack(), hostResult = makePopPickedResult()),
        warnings = listOf(HOST_RESULT_REPLACED_MESSAGE),
    )
}

private fun makePopFeedEntry(result: TestResult?): StackEntry {
    return StackEntry(
        id = FEED_ID,
        route = TestRoute.Feed,
        result = result,
    )
}

private fun makePopTabsEntry(feedEntry: StackEntry): StackEntry {
    return StackEntry(
        id = TABS_ID,
        route = TestRoute.Tabs,
        container = EntryContainer(
            stacks = listOf(ContainerStack(startRoute = TestRoute.Feed, entries = listOf(feedEntry))),
            activeStack = TestRoute.Feed,
        ),
    )
}

// Над выбором открыт ещё один экран (ссылка из onNewIntent): закрытие выбора его не снимает.
fun makePopHomePickerItemStack(): List<StackEntry> {
    return listOf(
        makePopHomeEntry(),
        makePopPickerEntry(),
        makePopItemEntry(),
    )
}
