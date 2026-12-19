package io.github.nakulov.strata.sample.sheet.home.feature.home.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.sheet.home.feature.home.model.SheetHomeState
import kotlinx.serialization.serializer

// Результат sheet приходит один раз: без сохранения убийство процесса его бы потеряло.
internal class SheetHomeSaver : Saver<SheetHomeState, SheetHomeSaved>(serializer<SheetHomeSaved>()) {

    override fun save(state: SheetHomeState): SheetHomeSaved {
        return SheetHomeSaved(count = state.count)
    }

    override fun restore(initial: SheetHomeState, saved: SheetHomeSaved): SheetHomeState {
        return initial.copy(count = saved.count)
    }
}
