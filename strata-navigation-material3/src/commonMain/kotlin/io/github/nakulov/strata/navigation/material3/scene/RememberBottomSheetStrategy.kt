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
 * Создаёт стратегию, которая показывает экраны с `BottomSheetPresentation` в bottom sheet Material3.
 *
 * ### Как работает
 * Оформление одно на все sheet приложения. Если оно изменилось, меняется и открытый sheet. Значения по умолчанию
 * берутся из темы, поэтому функцию вызывают внутри `MaterialTheme`. Если под sheet нет другого экрана, он занимает
 * всё окно.
 *
 * ### Пример
 * ```
 * StrataNavHost(holder, sceneStrategies = listOf(rememberBottomSheetStrategy()))
 * ```
 *
 * @param shape форма sheet
 * @param containerColor цвет фона
 * @param maxWidth наибольшая ширина на широком окне
 * @param dragHandleAction рисует полоску сверху; `null` — без полоски
 * @return стратегия для `StrataNavHost`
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
