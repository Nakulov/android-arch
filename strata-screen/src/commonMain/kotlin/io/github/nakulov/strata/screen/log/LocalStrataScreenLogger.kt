package io.github.nakulov.strata.screen.log

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Лог экранов приложения — в корне композиции рядом со `StrataNavHost`: `CompositionLocalProvider(
 * LocalStrataScreenLogger provides StrataScreenLogger { message -> appLog.warn(message) })`. `StrataScreen` читает
 * его при подключении ViewModel и передаёт ей и Router. По умолчанию — лог платформы: Android `Log.w` с тегом
 * `Strata`, десктоп `System.err`.
 */
public val LocalStrataScreenLogger: ProvidableCompositionLocal<StrataScreenLogger> =
    staticCompositionLocalOf { createPlatformLogger() }
