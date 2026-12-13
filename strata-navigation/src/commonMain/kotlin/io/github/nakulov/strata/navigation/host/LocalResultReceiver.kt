package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import io.github.nakulov.strata.navigation.holder.NavigationResultReceiver

private const val NO_RECEIVER =
    "Нет LocalResultReceiver: приём результата записи даёт StrataNavHost — экран вызван вне хоста"

/** Приём результата записи, которую рисует `StrataNavHost`: `LocalResultReceiver.current.takeResult()`. */
public val LocalResultReceiver: ProvidableCompositionLocal<NavigationResultReceiver> =
    staticCompositionLocalOf { error(NO_RECEIVER) }
