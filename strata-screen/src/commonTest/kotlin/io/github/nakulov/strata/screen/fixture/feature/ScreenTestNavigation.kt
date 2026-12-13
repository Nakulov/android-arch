package io.github.nakulov.strata.screen.fixture.feature

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.screen.news.NavigationNews

interface ScreenTestNavigation : NavigationNews {

    val command: NavigationCommand
}
