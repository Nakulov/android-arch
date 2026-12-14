package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface WizardNavigation : NavigationNews {

    data class OpenStep(
        val step: WizardRoute,
    ) : WizardNavigation

    data class Finished(
        val marks: Int,
    ) : WizardNavigation
}
