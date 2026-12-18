package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.lifecycle.ViewModel

internal class PaneTestViewModel(
    private val label: String,
    private val events: PaneEvents,
) : ViewModel() {

    init {
        events.onCreated(label)
    }

    override fun onCleared() {
        events.onCleared(label)
    }
}
