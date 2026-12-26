package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.command.Reduction
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackEntry

const val HOLDER_HOME_ID = "home"
const val HOLDER_TOP_ID = "item"
const val HOLDER_MISSING_ID = "missing"
const val HOLDER_ITEM_KEY = 7L
const val HOLDER_WARNING = "предупреждение"
const val HOLDER_REJECTED = "отказ"
const val HOLDER_ENCODED = "закодировано"

fun makeHolderStartState(): NavigationState {
    return NavigationState(
        root = listOf(
            StackEntry(id = HOLDER_HOME_ID, route = TestRoute.Home),
            StackEntry(id = HOLDER_TOP_ID, route = TestRoute.Item(id = HOLDER_ITEM_KEY)),
        ),
    )
}

fun makeHolderNextState(): NavigationState {
    return NavigationState(root = listOf(StackEntry(id = HOLDER_HOME_ID, route = TestRoute.Home)))
}

fun makeHolderPickedResult(): TestResult {
    return TestResult.Picked(id = HOLDER_ITEM_KEY)
}

fun makeHolderResultState(): NavigationState {
    return NavigationState(
        root = listOf(
            StackEntry(
                id = HOLDER_HOME_ID,
                route = TestRoute.Home,
                result = makeHolderPickedResult(),
            ),
        ),
    )
}

fun makeHolderCommand(): NavigationCommand.StackCommand {
    return NavigationCommand.Push(route = TestRoute.Picker)
}

internal fun makeHolderApplied(): Reduction {
    return Reduction.Applied(state = makeHolderNextState(), warnings = listOf(HOLDER_WARNING))
}

internal fun makeHolderRejected(): Reduction {
    return Reduction.Rejected(warning = HOLDER_REJECTED)
}

internal fun makeHolderBackApplied(): Reduction {
    return Reduction.Applied(state = makeHolderNextState())
}

// «Назад» показал другой экран, а не тот, что под верхним.
internal fun makeHolderOtherApplied(): Reduction {
    val otherEntry = StackEntry(id = HOLDER_MISSING_ID, route = TestRoute.Picker)
    return Reduction.Applied(state = NavigationState(root = listOf(otherEntry)))
}

fun makeHolderHostResultState(): NavigationState {
    return NavigationState(
        root = listOf(StackEntry(id = HOLDER_HOME_ID, route = TestRoute.Home)),
        hostResult = makeHolderPickedResult(),
    )
}
