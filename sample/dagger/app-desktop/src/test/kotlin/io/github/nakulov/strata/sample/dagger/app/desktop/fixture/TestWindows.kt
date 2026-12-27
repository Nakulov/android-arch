package io.github.nakulov.strata.sample.dagger.app.desktop.fixture

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner

// Исключение KT-TEST-6: окна рядом в одной композиции, у каждого свой владелец. Настоящему Window нужен экран, а в CI
// его нет.
@Composable
fun TestWindows(windows: Map<ViewModelStoreOwner, @Composable () -> Unit>) {
    Row {
        windows.forEach { (owner, content) ->
            key(owner) {
                Box(modifier = Modifier.weight(weight = 1f)) {
                    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) { content() }
                }
            }
        }
    }
}
