package io.github.nakulov.strata.sample.wizard.shell.feature.wizard

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardAction
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState

// Пример без загрузки: Effect — само действие.
internal class WizardActor : Actor<WizardAction, WizardState, WizardAction>() {

    init {
        handle<WizardAction.Mark>(PassThroughHandler())
        handle<WizardAction.Open>(PassThroughHandler())
        handle<WizardAction.Finish>(PassThroughHandler())
        handle<WizardAction.Next>(PassThroughHandler())
    }
}
