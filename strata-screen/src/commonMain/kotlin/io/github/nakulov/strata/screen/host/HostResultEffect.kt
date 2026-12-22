package io.github.nakulov.strata.screen.host

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.holder.NavigationResultReceiver

// Результат экрана, открытого Push держателя, получает Router Activity или окна, пока они видны: lifecycle не ниже
// STARTED. В фоне результат ждёт в дереве, как у скрытого экрана.
@Composable
internal fun HostResultEffect(receiver: NavigationResultReceiver, resultConsumer: (NavigationResult) -> Unit) {
    val lifecycleState by LocalLifecycleOwner.current
        .lifecycle
        .currentStateAsState()
    ResultEffect(
        isVisible = lifecycleState.isAtLeast(Lifecycle.State.STARTED),
        receiver = receiver,
        resultConsumer = resultConsumer,
    )
}
