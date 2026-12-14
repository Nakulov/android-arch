package io.github.nakulov.strata.core.log

/**
 * Лог ядра: предупреждения, которые не ошибки, — например `accept` после отмены scope фичи (сигнал утечки).
 * Владелец передаёт его в `Feature.start(scope, logger)`; экран Strata передаёт лог экрана сам.
 */
public fun interface StrataCoreLogger {

    public fun warn(message: String)
}
