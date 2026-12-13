package io.github.nakulov.strata.screen.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel

// Исключение KT-TEST-6: проба читает хранилище записи тем же SavedStateHolder из ViewModelStore записи, что создал
// StrataScreen, — иначе ключи фич в SavedStateHandle записи не увидеть. Ставится после экрана: хранилище уже создано.
@Composable
fun SavedStateProbe(keysConsumer: (Set<String>) -> Unit) {
    val storage = viewModel<SavedStateHolder>()
    LaunchedEffect(storage) {
        keysConsumer(storage.handle.keys())
    }
}
