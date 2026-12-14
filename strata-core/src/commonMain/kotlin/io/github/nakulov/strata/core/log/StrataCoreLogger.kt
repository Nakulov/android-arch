package io.github.nakulov.strata.core.log

/**
 * Лог ядра: предупреждения, которые не ошибки, — например `accept` после отмены scope фичи (сигнал утечки).
 * Приложение перенаправляет его одной строкой: `StrataCore.logger = StrataCoreLogger { message -> Timber.w(message) }`.
 */
public fun interface StrataCoreLogger {

    public fun warn(message: String)
}
