package io.github.nakulov.strata.navigation.host

import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.screen.Presentation
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.navigation.tree.NavigationState
import io.github.nakulov.strata.navigation.tree.StackEntry

const val ENTRY_FACTORY_ID = "home"
const val ENTRY_FACTORY_PRESENTATION_KEY = "presentation"
const val ENTRY_FACTORY_PRESENTATION_VALUE = "своя"

fun makeEntryFactoryEntry(): StackEntry {
    return StackEntry(id = ENTRY_FACTORY_ID, route = TestRoute.Home)
}

fun makeEntryFactoryState(): NavigationState {
    return NavigationState(root = listOf(makeEntryFactoryEntry()))
}

fun makeEntryFactoryScreens(): Screens {
    return Screens(
        setOf(
            screen<TestRoute.Home>(presentation = makeEntryFactoryPresentation()) { _ -> },
            screen<TestRoute.Feed> { _ -> },
            screen<TestRoute.Item> { _ -> },
            screen<TestRoute.Profile> { _ -> },
        ),
    )
}

private fun makeEntryFactoryPresentation(): Presentation {
    return object : Presentation {

        override val metadata: Map<String, Any> =
            mapOf(ENTRY_FACTORY_PRESENTATION_KEY to ENTRY_FACTORY_PRESENTATION_VALUE)
    }
}
