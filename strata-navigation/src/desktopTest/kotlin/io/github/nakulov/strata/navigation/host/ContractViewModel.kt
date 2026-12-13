package io.github.nakulov.strata.navigation.host

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

// handle — проверка 3 прототипа: createSavedStateHandle работает в ViewModel записи на десктопе.
class ContractViewModel(
    private val name: String,
    private val events: ContractEvents,
    val handle: SavedStateHandle,
) : ViewModel() {

    init {
        events.onCreated(name)
    }

    override fun onCleared() {
        events.onCleared(name)
    }
}
