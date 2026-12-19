package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.LifecycleOwner

/**
 * Lifecycle Activity или окна, в котором работает [StrataNavHost]. Вне хоста — `null`.
 *
 * ### Когда
 * Нужно отличить уход приложения в фон от перехода на другой экран. `LocalLifecycleOwner` экрана для этого не подходит:
 * он останавливается и при переходе.
 */
public val LocalNavHostLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner?> =
    staticCompositionLocalOf { null }
