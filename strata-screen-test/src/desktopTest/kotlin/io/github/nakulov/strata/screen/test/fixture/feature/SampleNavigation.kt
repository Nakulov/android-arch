package io.github.nakulov.strata.screen.test.fixture.feature

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.screen.news.NavigationNews

interface SampleNavigation : NavigationNews {

    val command: NavigationCommand
}
