package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackEntry

const val CREATE_HOLDER_CREATED_ID = "created"
const val CREATE_HOLDER_SAVED_ID = "saved"
const val CREATE_HOLDER_BROKEN_JSON = """{"root":[{"id":"$CREATE_HOLDER_SAVED_ID","route":{"type":"unknown"}}]}"""
const val CREATE_HOLDER_SAVED_JSON = """{"root":[{"id":"$CREATE_HOLDER_SAVED_ID","route":{"type":"home"}}]}"""

fun makeCreateHolderScreens(): Screens {
    return Screens(setOf(screen<TestRoute.Home> { _ -> }))
}

fun makeCreateHolderCreatedState(): NavigationState {
    return NavigationState(root = listOf(StackEntry(id = CREATE_HOLDER_CREATED_ID, route = TestRoute.Home)))
}

fun makeCreateHolderSavedState(): NavigationState {
    return NavigationState(root = listOf(StackEntry(id = CREATE_HOLDER_SAVED_ID, route = TestRoute.Home)))
}
