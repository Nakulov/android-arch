package io.github.nakulov.strata.navigation.material3.scene

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.scene.SceneStrategy
import io.github.nakulov.strata.navigation.Route

/**
 * Стратегия показа экранов с `BottomSheetPresentation` в `ModalBottomSheet` — для `StrataNavHost(sceneStrategies = …)`.
 * Оформление — из `MaterialTheme`: вызывай внутри темы приложения.
 */
@Composable
public fun rememberBottomSheetStrategy(): SceneStrategy<Route> {
    return remember { BottomSheetSceneStrategy() }
}
