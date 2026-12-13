package io.github.nakulov.strata.screen.host

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

// SavedStateHandle записи для фич экрана: ViewModel экрана создаёт пользователь, а createSavedStateHandle работает
// только в фабрике ViewModel — хранилище берётся отдельной ViewModel той же записи.
internal class SavedStateHolder(
    val handle: SavedStateHandle,
) : ViewModel()
