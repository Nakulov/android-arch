package io.github.nakulov.strata.sample.wizard.shell.router

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface WizardNavigation : NavigationNews {

    data class OpenStep(
        val step: Route,
    ) : WizardNavigation

    data class Finished(
        val marks: Int,
    ) : WizardNavigation
}
