package io.github.nakulov.strata.sample.dagger.home.main.view

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.view.ViewActions

internal interface HomeActions : ViewActions {

    fun selectSection(route: Route)
}
