package io.github.nakulov.strata.navigation.material3.scene

import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.navigation3.scene.SceneStrategy
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.material3.style.BottomSheetStyle

/**
 * Стратегия показа экранов с `BottomSheetPresentation` в `ModalBottomSheet` — для `StrataNavHost(sceneStrategies = …)`.
 * Оформление — одно на все sheet приложения, по умолчанию из `MaterialTheme`: [shape] — форма, [containerColor] — фон,
 * [maxWidth] — максимальная ширина, [dragHandleAction] — полоска, `null` — без неё. Смена оформления видна и в
 * открытом sheet. Вызывай внутри `MaterialTheme` приложения.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun rememberBottomSheetStrategy(
    shape: Shape = BottomSheetDefaults.ExpandedShape,
    containerColor: Color = BottomSheetDefaults.ContainerColor,
    maxWidth: Dp = BottomSheetDefaults.SheetMaxWidth,
    dragHandleAction: @Composable (() -> Unit)? = { BottomSheetDefaults.DragHandle() },
): SceneStrategy<Route> {
    val styleState = rememberUpdatedState(
        BottomSheetStyle(
            shape = shape,
            containerColor = containerColor,
            maxWidth = maxWidth,
            dragHandleAction = dragHandleAction,
        ),
    )
    return remember(styleState) { BottomSheetSceneStrategy(styleState) }
}
