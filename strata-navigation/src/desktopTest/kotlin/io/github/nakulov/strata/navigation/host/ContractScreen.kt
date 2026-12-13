package io.github.nakulov.strata.navigation.host

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel

// Исключение KT-TEST-6: экран прототипа записывает вход, выход и создание ViewModel — по ним проверяется контракт
// Navigation 3; счётчик rememberSaveable показывает, сохранилось ли состояние записи.
@Composable
fun ContractScreen(key: ContractKey, events: ContractEvents) {
    viewModel {
        ContractViewModel(
            key.name,
            events,
            createSavedStateHandle(),
        )
    }
    var counter by rememberSaveable { mutableIntStateOf(value = 0) }
    DisposableEffect(key.id) {
        events.onEntered(key.name)
        onDispose { events.onExited(key.name) }
    }
    BasicText(
        text = "${key.name}:$counter",
        modifier = Modifier.clickable { counter += 1 },
    )
}
