package io.github.nakulov.strata.sample.wizard.shell.feature.wizard

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardAction
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
import kotlinx.coroutines.flow.flowOf

// Пример без загрузки: Effect — само действие.
internal class WizardActor : Actor<WizardAction, WizardState, WizardAction>() {

    init {
        passThrough<WizardAction.Mark>()
        passThrough<WizardAction.Open>()
        passThrough<WizardAction.Finish>()
    }

    private inline fun <reified A : WizardAction> passThrough() {
        on<A>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
    }
}
