package io.github.nakulov.strata.navigation.host

import io.github.nakulov.strata.navigation.TestRoute
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen

fun makeRememberScreens(): Screens {
    return Screens(setOf(screen<TestRoute.Home> { _ -> }))
}
