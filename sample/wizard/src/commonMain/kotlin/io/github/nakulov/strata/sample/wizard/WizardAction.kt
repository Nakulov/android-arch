package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish

internal sealed interface WizardAction : Action {

    data object Mark : WizardAction, Wish

    data class Open(
        val step: WizardRoute,
    ) : WizardAction,
        Wish

    data object Finish : WizardAction, Wish
}
