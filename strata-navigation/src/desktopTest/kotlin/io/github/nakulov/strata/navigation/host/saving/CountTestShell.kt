package io.github.nakulov.strata.navigation.host.saving

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.nakulov.strata.navigation.screen.ContainerScope

// Исключение KT-TEST-6: оболочка теста сохранения. Клик по счёту увеличивает его; один счёт живёт в SavedStateHandle
// записи-контейнера, другой — в rememberSaveable: на экране видно, что восстановилось. label различает оболочки.
@Composable
fun CountTestShell(label: String, scope: ContainerScope) {
    val viewModel = viewModel { SavedCountViewModel(createSavedStateHandle()) }
    val handleCount by viewModel.count
        .collectAsState()
    var saveableCount by rememberSaveable { mutableIntStateOf(value = 0) }
    Column {
        BasicText(
            text = "$label · SavedStateHandle: $handleCount",
            modifier = Modifier.clickable { viewModel.increment() },
        )
        BasicText(
            text = "$label · rememberSaveable: $saveableCount",
            modifier = Modifier.clickable { saveableCount += 1 },
        )
        scope.Content()
    }
}
