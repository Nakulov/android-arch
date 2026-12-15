package io.github.nakulov.strata.sample.app.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner

/** Подключает [input] к диспетчеру «назад» композиции на время её жизни. */
@Composable
fun AppBackInputEffect(input: AppBackInput) {
    val owner = checkNotNull(LocalNavigationEventDispatcherOwner.current) { "Нет владельца диспетчера «назад»" }
    val dispatcher = owner.navigationEventDispatcher
    DisposableEffect(dispatcher, input) {
        dispatcher.addInput(input)
        onDispose { dispatcher.removeInput(input) }
    }
}
