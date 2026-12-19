package io.github.nakulov.strata.sample.windows.main.feature.windows.saving

import io.github.nakulov.strata.core.saving.Saver
import io.github.nakulov.strata.sample.windows.main.feature.windows.model.WindowsState
import kotlinx.serialization.serializer

// Пустая строка — обычное значение: после убийства процесса подсказка в очищенное поле не возвращается.
internal class WindowsSaver : Saver<WindowsState, WindowsSaved>(serializer<WindowsSaved>()) {

    override fun save(state: WindowsState): WindowsSaved {
        return WindowsSaved(text = state.text)
    }

    override fun restore(initial: WindowsState, saved: WindowsSaved): WindowsState {
        return initial.copy(text = saved.text)
    }
}
