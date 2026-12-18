package io.github.nakulov.strata.navigation.adaptive.scene

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner

// Подключает input к диспетчеру «назад» композиции на время её жизни.
@Composable
internal fun PaneBackInputEffect(input: PaneBackInput) {
    val owner = checkNotNull(LocalNavigationEventDispatcherOwner.current) { "Нет владельца диспетчера «назад»" }
    val dispatcher = owner.navigationEventDispatcher
    DisposableEffect(dispatcher, input) {
        dispatcher.addInput(input)
        onDispose { dispatcher.removeInput(input) }
    }
}
