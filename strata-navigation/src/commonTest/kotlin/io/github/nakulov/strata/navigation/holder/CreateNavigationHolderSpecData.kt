package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.command.IfExists
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackEntry

const val CREATE_HOLDER_CREATED_ID = "created"
const val CREATE_HOLDER_SAVED_ID = "saved"
const val CREATE_HOLDER_BROKEN_JSON = """{"root":[{"id":"$CREATE_HOLDER_SAVED_ID","route":{"type":"unknown"}}]}"""

// Дерево с ключами контейнера, какими они были до переименования вкладок в стеки.
const val CREATE_HOLDER_OLD_KEYS_JSON =
    """{"root":[{"id":"$CREATE_HOLDER_SAVED_ID","route":{"type":"home"},"container":{"tabs":[""" +
        """{"tab":{"type":"home"},"entries":[{"id":"inner","route":{"type":"home"}}]}],""" +
        """"active_tab":{"type":"home"}}}]}"""
const val CREATE_HOLDER_SAVED_JSON = """{"root":[{"id":"$CREATE_HOLDER_SAVED_ID","route":{"type":"home"}}]}"""

const val CREATE_HOLDER_DETAIL_ID = "detail"
const val CREATE_HOLDER_MISSING_ID = "missing"
const val CREATE_HOLDER_DETAIL_KEY = 7L
const val CREATE_HOLDER_STEP_KEY = 8L
const val CREATE_HOLDER_DETAIL_JSON =
    """{"root":[{"id":"$CREATE_HOLDER_SAVED_ID","route":{"type":"home"}},""" +
        """{"id":"$CREATE_HOLDER_DETAIL_ID","route":{"type":"item","id":$CREATE_HOLDER_DETAIL_KEY}}]}"""

fun makeCreateHolderScreens(): Screens {
    return Screens(setOf(screen<TestRoute.Home> { _ -> }, screen<TestRoute.Item> { _ -> }))
}

fun makeCreateHolderDetailOnSelf(ifExists: IfExists): NavigationCommand {
    val push = NavigationCommand.Push(route = TestRoute.Item(id = CREATE_HOLDER_DETAIL_KEY), ifExists = ifExists)
    return NavigationCommand.OnSelf(command = push)
}

// Порядок шагов виден по итогу: Replace до Push заменил бы сам список.
fun makeCreateHolderSequenceOnSelf(): NavigationCommand {
    val sequence = NavigationCommand.Sequence(
        commands = listOf(
            NavigationCommand.Push(route = TestRoute.Item(id = CREATE_HOLDER_STEP_KEY)),
            NavigationCommand.Replace(route = TestRoute.Item(id = CREATE_HOLDER_DETAIL_KEY)),
        ),
    )
    return NavigationCommand.OnSelf(command = sequence)
}

fun makeCreateHolderRootOnSelf(): NavigationCommand {
    val push = NavigationCommand.Push(route = TestRoute.Item(id = CREATE_HOLDER_DETAIL_KEY))
    return NavigationCommand.OnSelf(command = NavigationCommand.OnRoot(command = push))
}

// Список и открытая над ним деталь; id детали говорит, та же это запись или новая.
fun makeCreateHolderDetailState(detailId: String): NavigationState {
    return NavigationState(
        root = listOf(
            StackEntry(id = CREATE_HOLDER_SAVED_ID, route = TestRoute.Home),
            StackEntry(id = detailId, route = TestRoute.Item(id = CREATE_HOLDER_DETAIL_KEY)),
        ),
    )
}

fun makeCreateHolderCreatedState(): NavigationState {
    return NavigationState(root = listOf(StackEntry(id = CREATE_HOLDER_CREATED_ID, route = TestRoute.Home)))
}

fun makeCreateHolderSavedState(): NavigationState {
    return NavigationState(root = listOf(StackEntry(id = CREATE_HOLDER_SAVED_ID, route = TestRoute.Home)))
}
