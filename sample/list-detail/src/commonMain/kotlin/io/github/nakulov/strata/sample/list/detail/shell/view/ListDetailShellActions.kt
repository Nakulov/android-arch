package io.github.nakulov.strata.sample.list.detail.shell.view

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.view.ViewActions

internal interface ListDetailShellActions : ViewActions {

    fun selectTab(tab: Route)
}
