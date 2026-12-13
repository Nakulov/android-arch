package io.github.nakulov.strata.navigation.host

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import io.github.nakulov.strata.navigation.holder.Navigator

private const val NO_NAVIGATOR = "Нет LocalNavigator: Navigator записи даёт StrataNavHost — экран вызван вне хоста"

/**
 * `Navigator` записи, которую рисует `StrataNavHost`: экран берёт его `LocalNavigator.current`; тест экрана
 * подставляет `RecordingNavigator` из `strata-navigation-test`.
 */
public val LocalNavigator: ProvidableCompositionLocal<Navigator> = staticCompositionLocalOf { error(NO_NAVIGATOR) }
