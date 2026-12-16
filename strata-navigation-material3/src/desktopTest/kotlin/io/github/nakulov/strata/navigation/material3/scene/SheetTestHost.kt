package io.github.nakulov.strata.navigation.material3.scene

import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.host.StrataNavHost

// Хост со стратегией sheet; backInput подключён к диспетчеру «назад» композиции на время её жизни, handleText —
// полоска приложения вместо полоски Material3, shape, containerColor и maxWidth — оформление sheet приложения.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SheetTestHost(
    holder: NavigationHolder,
    backInput: SheetBackInput,
    handleText: String = SHEET_HANDLE,
    shape: Shape = BottomSheetDefaults.ExpandedShape,
    containerColor: Color = BottomSheetDefaults.ContainerColor,
    maxWidth: Dp = BottomSheetDefaults.SheetMaxWidth,
) {
    val owner = checkNotNull(LocalNavigationEventDispatcherOwner.current) { "Нет владельца диспетчера «назад»" }
    val dispatcher = owner.navigationEventDispatcher
    DisposableEffect(dispatcher, backInput) {
        dispatcher.addInput(backInput)
        onDispose { dispatcher.removeInput(backInput) }
    }
    val strategy = rememberBottomSheetStrategy(
        shape = shape,
        containerColor = containerColor,
        maxWidth = maxWidth,
        dragHandleAction = { BasicText(text = handleText) },
    )
    StrataNavHost(holder, sceneStrategies = listOf(strategy))
}
