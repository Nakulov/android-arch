package io.github.nakulov.strata.sample.wizard.shell.feature.wizard.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.wizard.shell.feature.wizard.model.WizardState
import kotlinx.serialization.serializer

// Сохраняется только счёт: остальное состояние фича получает заново при создании.
internal class WizardSaver : Saver<WizardState, WizardSaved>(serializer<WizardSaved>()) {

    override fun save(state: WizardState): WizardSaved {
        return WizardSaved(marks = state.marks)
    }

    override fun restore(initial: WizardState, saved: WizardSaved): WizardState {
        return initial.copy(marks = saved.marks)
    }
}
