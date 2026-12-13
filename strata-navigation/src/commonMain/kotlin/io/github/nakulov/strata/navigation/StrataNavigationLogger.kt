package io.github.nakulov.strata.navigation

/**
 * Лог навигации: предупреждения, которые не ошибки, — команда не выполнена, незабранный результат заменён.
 * Приложение перенаправляет его одной строкой:
 * `StrataNavigation.logger = StrataNavigationLogger { message -> Timber.w(message) }`.
 */
public fun interface StrataNavigationLogger {

    public fun warn(message: String)
}
