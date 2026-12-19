package io.github.nakulov.strata.sample.wizard.shell.feature.wizard.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
import kotlinx.serialization.serializer

// Состояние сохраняется как есть: после убийства процесса шаг мастера видит прежний счёт.
internal class WizardSaver : Saver<WizardState, WizardState>(serializer<WizardState>()) {

    override fun save(state: WizardState): WizardState {
        return state
    }

    override fun restore(initial: WizardState, saved: WizardState): WizardState {
        return saved
    }
}
