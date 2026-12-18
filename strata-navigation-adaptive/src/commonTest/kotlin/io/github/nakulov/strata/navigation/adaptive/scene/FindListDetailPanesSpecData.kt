package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.metadata
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.host.StackKey
import io.github.nakulov.strata.navigation.screen.Presentation
import io.mockk.mockk

private const val TAB_STACK = "вкладка"
private const val ROOT_STACK = "корень"

fun makePaneEntry(key: String, presentation: Presentation): NavEntry<Route> {
    return makeStackEntry(
        key,
        presentation,
        TAB_STACK,
    )
}

fun makeRootPaneEntry(key: String, presentation: Presentation): NavEntry<Route> {
    return makeStackEntry(
        key,
        presentation,
        ROOT_STACK,
    )
}

private fun makeStackEntry(
    key: String,
    presentation: Presentation,
    stack: String,
): NavEntry<Route> {
    return NavEntry(
        key = mockk<Route>(),
        contentKey = key,
        metadata = presentation.metadata + metadata { put(StackKey, stack) },
    ) { _ -> }
}
