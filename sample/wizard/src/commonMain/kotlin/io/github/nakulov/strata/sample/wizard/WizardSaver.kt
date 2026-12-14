package io.github.nakulov.strata.sample.wizard

import io.github.nakulov.strata.core.saving.Saver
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
