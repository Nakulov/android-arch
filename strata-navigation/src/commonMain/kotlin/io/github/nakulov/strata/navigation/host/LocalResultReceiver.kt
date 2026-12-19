package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import io.github.nakulov.strata.navigation.holder.NavigationResultReceiver

private const val NO_RECEIVER =
    "Нет LocalResultReceiver: приём результата записи даёт StrataNavHost — экран вызван вне хоста"

/**
 * Приёмник результата текущего экрана. Даёт его [StrataNavHost], чтение вне хоста — ошибка [IllegalStateException].
 * Экрану на `StrataScreen` он не нужен: тот забирает результат сам.
 */
public val LocalResultReceiver: ProvidableCompositionLocal<NavigationResultReceiver> =
    staticCompositionLocalOf { error(NO_RECEIVER) }
