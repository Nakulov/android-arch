package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.nakulov.strata.navigation.screen.ContainerScope

// Исключение KT-TEST-6: оболочка теста сохранения. Клик по счёту увеличивает его; счёт живёт в SavedStateHandle
// записи-контейнера — на экране видно, что из него восстановилось. label различает оболочки.
@Composable
fun CountTestShell(label: String, scope: ContainerScope) {
    val viewModel = viewModel { SavedCountViewModel(createSavedStateHandle()) }
    val count by viewModel.count
        .collectAsState()
    Column {
        BasicText(
            text = "$label · SavedStateHandle: $count",
            modifier = Modifier.clickable { viewModel.increment() },
        )
        scope.Content()
    }
}
