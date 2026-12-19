package io.github.nakulov.strata.screen.log

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Лог, в который пишут экраны. По умолчанию — лог платформы: `Log.w` с тегом `Strata` на Android, `System.err` на
 * десктопе.
 *
 * ### Когда
 * Предупреждения нужны в логе приложения. Значение задают в корне композиции, вокруг `StrataNavHost`.
 *
 * ### Пример
 * ```
 * val logger = StrataScreenLogger { message -> appLog.warn(message) }
 * CompositionLocalProvider(LocalStrataScreenLogger provides logger) {
 *     StrataNavHost(holder)
 * }
 * ```
 */
public val LocalStrataScreenLogger: ProvidableCompositionLocal<StrataScreenLogger> =
    staticCompositionLocalOf { createPlatformLogger() }
