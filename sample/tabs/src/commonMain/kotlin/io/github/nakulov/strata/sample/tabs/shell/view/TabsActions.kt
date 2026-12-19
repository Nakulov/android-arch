package io.github.nakulov.strata.sample.tabs.shell.view

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.view.ViewActions

internal interface TabsActions : ViewActions {

    fun selectTab(tab: Route)
}
