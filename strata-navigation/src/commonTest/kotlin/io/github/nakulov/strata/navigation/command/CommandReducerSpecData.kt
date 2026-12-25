package io.github.nakulov.strata.navigation.command

import io.github.nakulov.strata.navigation.FEED_ID
import io.github.nakulov.strata.navigation.HOME_ID
import io.github.nakulov.strata.navigation.ITEM_ID
import io.github.nakulov.strata.navigation.ITEM_KEY
import io.github.nakulov.strata.navigation.TABS_ID
import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.makeFeedEntry
import io.github.nakulov.strata.navigation.makeHomeOnlyState
import io.github.nakulov.strata.navigation.makeNestedTreeState
import io.github.nakulov.strata.navigation.makeProfileEntry
import io.github.nakulov.strata.navigation.tree.ContainerStack
import io.github.nakulov.strata.navigation.tree.EntryContainer
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackAddress
import io.github.nakulov.strata.navigation.tree.StackEntry
import io.github.nakulov.strata.navigation.tree.StackTarget

const val COMMAND_MISSING_ID = "missing"
const val FIRST_WARNING = "первое"
const val SECOND_WARNING = "второе"
const val REJECTED_WARNING = "отказ"
const val SOURCE_GONE_MESSAGE =
    "Команда от записи, которой нет в дереве: экран ушёл из стека (двойной тап, запоздалая загрузка)"
const val SOURCE_NOT_ON_TOP_MESSAGE =
    "Команда от записи не на вершине своего стека: над экраном открыт другой (диалог, экран)"
const val SOURCE_STACK_COVERED_MESSAGE =
    "OnSelf от записи, стек которой закрыт: над контейнером открыт экран другого стека"
const val ON_PARENT_AT_ROOT_MESSAGE = "OnParent в корневом стеке: у корня нет уровня выше"
const val ON_CHILD_NOT_CONTAINER_MESSAGE =
    "OnChild: на вершине стека не контейнер — стек шагов адресует Router контейнера"
const val COMMAND_PICKER_ID = "picker"
const val ON_TOP_STACK_COVERED_MESSAGE =
    "OnTop от записи, стек которой закрыт: над контейнером открыт экран другого стека"
const val ON_TOP_ALREADY_OPEN_MESSAGE =
    "OnTop от записи, открытый ею экран ещё не закрыт (двойной тап, другая кнопка, запоздалая команда)"
const val ON_TOP_PARENT_AT_ROOT_MESSAGE = "OnTop(stack = Parent) в корневом стеке: у корня нет уровня выше"
const val ON_TOP_FEED_BOUNDARY = 0
const val ON_TOP_TABS_BOUNDARY = 1
const val CLOSED_ENTRY_GONE_MESSAGE = "Запись чужой Activity уже снята: результат не доставлен"
const val CLOSED_ENTRY_FIRST_MESSAGE = "Запись чужой Activity — первая в стеке: снять её нельзя, результат не доставлен"
const val CLOSED_ITEM_INDEX = 1

// Лента открыла выбор поверх элемента командой OnTop, выбор ещё не закрыт.
fun makeCommandOpenedTreeState(): NavigationState {
    val tabs = StackEntry(
        id = TABS_ID,
        route = TestRoute.Tabs,
        container = EntryContainer(
            stacks = listOf(
                ContainerStack(
                    startRoute = TestRoute.Feed,
                    entries = listOf(
                        StackEntry(id = FEED_ID, route = TestRoute.Feed),
                        StackEntry(id = ITEM_ID, route = TestRoute.Item(id = ITEM_KEY)),
                        StackEntry(
                            id = COMMAND_PICKER_ID,
                            route = TestRoute.Picker,
                            openerId = FEED_ID,
                        ),
                    ),
                ),
            ),
            activeStack = TestRoute.Feed,
        ),
    )
    return NavigationState(root = listOf(StackEntry(id = HOME_ID, route = TestRoute.Home), tabs))
}

fun makeCommandTreeState(): NavigationState {
    val tabs = StackEntry(
        id = TABS_ID,
        route = TestRoute.Tabs,
        container = EntryContainer(
            stacks = listOf(
                ContainerStack(
                    startRoute = TestRoute.Feed,
                    entries = listOf(
                        StackEntry(id = FEED_ID, route = TestRoute.Feed),
                        StackEntry(id = ITEM_ID, route = TestRoute.Item(id = ITEM_KEY)),
                    ),
                ),
            ),
            activeStack = TestRoute.Feed,
        ),
    )
    return NavigationState(root = listOf(StackEntry(id = HOME_ID, route = TestRoute.Home), tabs))
}

internal fun makeCommandRootTarget(): StackTarget {
    return StackTarget(state = makeCommandTreeState(), address = StackAddress.Root)
}

internal fun makeCommandFeedTarget(): StackTarget {
    return StackTarget(
        state = makeCommandTreeState(),
        address = StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Feed),
    )
}

// Лента внутреннего контейнера во вкладке профиля: уровень выше — вкладка профиля, корень — стек экранов окна.
internal fun makeCommandNestedParentTarget(): StackTarget {
    return StackTarget(
        state = makeNestedTreeState(),
        address = StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Profile),
    )
}

internal fun makeCommandNestedRootTarget(): StackTarget {
    return StackTarget(state = makeNestedTreeState(), address = StackAddress.Root)
}

internal fun makeHomeOnlyFeedTarget(): StackTarget {
    return StackTarget(
        state = makeHomeOnlyState(),
        address = StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Feed),
    )
}

fun makePickerOnlyCommandState(): NavigationState {
    return NavigationState(root = listOf(StackEntry(id = COMMAND_PICKER_ID, route = TestRoute.Picker)))
}

internal fun makeFirstApplied(): Reduction {
    return Reduction.Applied(state = makeHomeOnlyState(), warnings = listOf(FIRST_WARNING))
}

internal fun makeTreeApplied(): Reduction {
    return Reduction.Applied(state = makeCommandTreeState(), warnings = listOf(FIRST_WARNING))
}

internal fun makeSecondApplied(): Reduction {
    return Reduction.Applied(state = makePickerOnlyCommandState(), warnings = listOf(SECOND_WARNING))
}

internal fun makeSequenceApplied(): Reduction {
    return Reduction.Applied(state = makePickerOnlyCommandState(), warnings = listOf(FIRST_WARNING, SECOND_WARNING))
}

fun makeTwoPopsSequence(): NavigationCommand.StackCommand {
    return NavigationCommand.Sequence(commands = listOf(NavigationCommand.Pop(), NavigationCommand.Pop()))
}

fun makeOnRootThenPopSequence(): NavigationCommand.StackCommand {
    return NavigationCommand.Sequence(
        commands = listOf(
            NavigationCommand.OnRoot(command = NavigationCommand.Pop()),
            NavigationCommand.Pop(),
        ),
    )
}

fun makePopThenOnParentSequence(): NavigationCommand.StackCommand {
    return NavigationCommand.Sequence(
        commands = listOf(
            NavigationCommand.Pop(),
            NavigationCommand.OnParent(command = NavigationCommand.Pop()),
        ),
    )
}

// Контейнер с лентой и профилем, активен профиль: дерево после SelectStack(Profile).
fun makeProfileTreeState(): NavigationState {
    val tabs = StackEntry(
        id = TABS_ID,
        route = TestRoute.Tabs,
        container = EntryContainer(
            stacks = listOf(
                ContainerStack(startRoute = TestRoute.Feed, entries = listOf(makeFeedEntry())),
                ContainerStack(startRoute = TestRoute.Profile, entries = listOf(makeProfileEntry())),
            ),
            activeStack = TestRoute.Profile,
        ),
    )
    return NavigationState(root = listOf(tabs))
}

internal fun makeProfileApplied(): Reduction {
    return Reduction.Applied(state = makeProfileTreeState(), warnings = listOf(FIRST_WARNING))
}

internal fun makeCommandProfileTarget(): StackTarget {
    return StackTarget(
        state = makeProfileTreeState(),
        address = StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Profile),
    )
}

// Стек ленты, пока активен профиль: вкладка фоновая, экрана над вкладками нет.
internal fun makeBackgroundFeedTarget(): StackTarget {
    return StackTarget(
        state = makeProfileTreeState(),
        address = StackAddress.Container(containerId = TABS_ID, startRoute = TestRoute.Feed),
    )
}

fun makeSelectProfileThenStepSequence(): NavigationCommand.StackCommand {
    return NavigationCommand.Sequence(
        commands = listOf(
            NavigationCommand.SelectStack(stack = TestRoute.Profile),
            NavigationCommand.OnChild(command = NavigationCommand.Push(route = TestRoute.Picker)),
        ),
    )
}

fun makeCommandPickedResult(): TestResult {
    return TestResult.Picked(id = ITEM_KEY)
}
