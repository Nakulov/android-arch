package io.github.nakulov.strata.sample.list.detail.shell.view

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.settings.router.ItemSettingsRoute
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailRoute

const val TITLED_TAB = "Вкладка"

fun makePanelTabs(): List<Route> {
    return listOf(ListDetailRoute, ItemSettingsRoute)
}

// Надпись — только у первой вкладки.
fun makePanelTitles(): Map<Route, String> {
    return mapOf(ListDetailRoute to TITLED_TAB)
}
