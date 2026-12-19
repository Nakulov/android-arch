package io.github.nakulov.strata.sample.tabs.shell.view

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.tabs.note.router.NoteRoute
import io.github.nakulov.strata.sample.tabs.shell.router.TabsRoute

const val TITLED_TAB = "Заметка"

fun makePanelTabs(): List<Route> {
    return listOf(NoteRoute, TabsRoute)
}

// Надпись — только у первой вкладки.
fun makePanelTitles(): Map<Route, String> {
    return mapOf(NoteRoute to TITLED_TAB)
}
