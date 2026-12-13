package io.github.nakulov.strata.navigation.holder

import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackEntry

const val VIEW_MODEL_STATE_KEY = "io.github.nakulov.strata.navigation.state"
const val VIEW_MODEL_ITEM_KEY = 7L
const val VIEW_MODEL_HOME_ID = "home"
const val VIEW_MODEL_ITEM_ID = "item"
const val VIEW_MODEL_TWO_ENTRIES =
    """{"root":[{"id":"$VIEW_MODEL_HOME_ID","route":{"type":"home"}},""" +
        """{"id":"$VIEW_MODEL_ITEM_ID","route":{"type":"item","id":7}}]}"""
const val VIEW_MODEL_ONE_ENTRY = """{"root":[{"id":"$VIEW_MODEL_HOME_ID","route":{"type":"home"}}]}"""

fun makeViewModelScreens(): Screens {
    return Screens(setOf(screen<TestRoute.Home> { _ -> }, screen<TestRoute.Item> { _ -> }))
}

fun makeViewModelTwoEntriesState(): NavigationState {
    return NavigationState(
        root = listOf(
            StackEntry(id = VIEW_MODEL_HOME_ID, route = TestRoute.Home),
            StackEntry(id = VIEW_MODEL_ITEM_ID, route = TestRoute.Item(id = VIEW_MODEL_ITEM_KEY)),
        ),
    )
}
