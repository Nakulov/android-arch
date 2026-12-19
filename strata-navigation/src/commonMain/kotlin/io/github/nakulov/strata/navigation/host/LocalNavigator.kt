package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import io.github.nakulov.strata.navigation.holder.Navigator

private const val NO_NAVIGATOR = "Нет LocalNavigator: Navigator записи даёт StrataNavHost — экран вызван вне хоста"

/**
 * Навигация текущего экрана. Даёт её [StrataNavHost], чтение вне хоста — ошибка [IllegalStateException]. В тесте экрана
 * её заменяет `RecordingNavigator` из `strata-navigation-test`.
 *
 * ### Пример
 * ```
 * val navigator = LocalNavigator.current
 * Button(onClick = { navigator.execute(NavigationCommand.Push(route = FilterRoute)) }) { … }
 * ```
 */
public val LocalNavigator: ProvidableCompositionLocal<Navigator> = staticCompositionLocalOf { error(NO_NAVIGATOR) }
