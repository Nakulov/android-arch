package io.github.nakulov.strata.navigation.host

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

// Исключение KT-TEST-6: экран теста хоста с обычным Compose Dialog — не записью стека. Диалог открыт сразу, его
// закрытие и очистка ViewModel экрана отмечаются в событиях: по ним видно, кого закрыл «назад» — диалог или экран.
@Composable
fun ComposeDialogTestScreen(label: String, events: HostEvents) {
    var isDialogShown by remember { mutableStateOf(value = true) }
    viewModel<ViewModel> {
        object : ViewModel() {
            override fun onCleared() {
                events.onViewModelCleared(label)
            }
        }
    }
    BasicText(text = label)
    if (isDialogShown) {
        Dialog(
            onDismissRequest = {
                isDialogShown = false
                events.onDialogDismissed()
            },
        ) {
            BasicText(text = HOST_COMPOSE_DIALOG_TEXT)
        }
    }
}
