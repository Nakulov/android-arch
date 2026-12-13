package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.strata.navigation.TestResult
import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.command.Reduction
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackAddress
import io.github.nakulov.strata.navigation.tree.StackEntry
import io.github.nakulov.strata.navigation.tree.StackTarget

const val HOLDER_HOME_ID = "home"
const val HOLDER_TOP_ID = "item"
const val HOLDER_CREATED_ID = "created"
const val HOLDER_ITEM_KEY = 7L
const val HOLDER_WARNING = "предупреждение"
const val HOLDER_REJECTED = "отказ"
const val HOLDER_ENCODED = "закодировано"
const val HOLDER_SAVED_ID = "saved"
const val HOLDER_SAVED_JSON = """{"root":[{"id":"$HOLDER_SAVED_ID","route":{"type":"home"}}]}"""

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

fun makeHolderTakenState(): NavigationState {
    return NavigationState(root = listOf(StackEntry(id = HOLDER_HOME_ID, route = TestRoute.Home)))
}

fun makeHolderCommand(): NavigationCommand {
    return NavigationCommand.Push(route = TestRoute.Picker)
}

internal fun makeHolderRootTarget(): StackTarget {
    return StackTarget(state = makeHolderStartState(), address = StackAddress.Root)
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

fun makeHolderScreens(): Screens {
    return Screens(setOf(screen<TestRoute.Home> { _ -> }))
}

fun makeHolderCreatedState(): NavigationState {
    return NavigationState(root = listOf(StackEntry(id = HOLDER_CREATED_ID, route = TestRoute.Home)))
}

fun makeHolderSavedState(): NavigationState {
    return NavigationState(root = listOf(StackEntry(id = HOLDER_SAVED_ID, route = TestRoute.Home)))
}
