package io.github.nakulov.strata.navigation.log

/**
 * Лог навигации: предупреждения, которые не ошибки, — команда не выполнена, незабранный результат заменён.
 * Держателю лог передаётся при создании, по умолчанию — лог платформы: Android `Log.w` с тегом `Strata`,
 * десктоп `System.err`. Приложение направляет его в свой лог одной строкой:
 * `StrataNavigationLogger { message -> appLog.warn(message) }`.
 */
public fun interface StrataNavigationLogger {

    public fun warn(message: String)
}
