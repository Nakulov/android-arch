package io.github.nakulov.strata.navigation.material3.scene

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.host.StrataNavHost

/** Хост со стратегией sheet; [backInput] подключён к диспетчеру «назад» композиции на время её жизни. */
@Composable
internal fun SheetTestHost(holder: NavigationHolder, backInput: SheetBackInput) {
    val owner = checkNotNull(LocalNavigationEventDispatcherOwner.current) { "Нет владельца диспетчера «назад»" }
    val dispatcher = owner.navigationEventDispatcher
    DisposableEffect(dispatcher, backInput) {
        dispatcher.addInput(backInput)
        onDispose { dispatcher.removeInput(backInput) }
    }
    StrataNavHost(holder, sceneStrategies = listOf(rememberBottomSheetStrategy()))
}
