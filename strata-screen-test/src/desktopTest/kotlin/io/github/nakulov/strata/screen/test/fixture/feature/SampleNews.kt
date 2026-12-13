package io.github.nakulov.strata.screen.test.fixture.feature

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.screen.news.ViewNews

sealed interface SampleNews {

    data class Shown(
        val count: Int,
    ) : SampleNews, ViewNews

    data class Opened(
        override val command: NavigationCommand,
    ) : SampleNews, SampleNavigation
}
