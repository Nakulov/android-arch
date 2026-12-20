package io.github.nakulov.strata.navigation.host.saving

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow

private const val COUNT_KEY = "count"

// ViewModel оболочки в тесте: счёт — в SavedStateHandle, как состояние фич у StrataContainerScreen.
class SavedCountViewModel(
    private val handle: SavedStateHandle,
) : ViewModel() {

    val count: StateFlow<Int> = handle.getStateFlow(COUNT_KEY, initialValue = 0)

    fun increment() {
        handle[COUNT_KEY] = count.value + 1
    }
}
