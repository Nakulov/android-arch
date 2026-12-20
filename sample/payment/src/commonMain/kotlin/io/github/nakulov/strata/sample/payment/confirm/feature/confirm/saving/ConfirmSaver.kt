package io.github.nakulov.strata.sample.payment.confirm.feature.confirm.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.payment.confirm.feature.confirm.model.ConfirmState
import kotlinx.serialization.serializer

// Раскрытие выбрал пользователь: после убийства процесса экран такой, каким его оставили.
internal class ConfirmSaver : Saver<ConfirmState, ConfirmSaved>(serializer<ConfirmSaved>()) {

    override fun save(state: ConfirmState): ConfirmSaved {
        return ConfirmSaved(isHintShown = state.isHintShown)
    }

    override fun restore(initial: ConfirmState, saved: ConfirmSaved): ConfirmState {
        return initial.copy(isHintShown = saved.isHintShown)
    }
}
