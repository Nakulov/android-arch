package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.LifecycleOwner

/**
 * Lifecycle владельца `StrataNavHost` — Activity или окна. `LocalLifecycleOwner` записи Navigation 3 останавливает и
 * при переходах; этот останавливается, только когда остановлен сам владелец. Вне `StrataNavHost` — `null`.
 */
public val LocalNavHostLifecycleOwner: ProvidableCompositionLocal<LifecycleOwner?> =
    staticCompositionLocalOf { null }
