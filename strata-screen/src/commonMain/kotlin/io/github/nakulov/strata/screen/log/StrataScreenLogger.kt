package io.github.nakulov.strata.screen.log

/**
 * Лог экрана: предупреждения, которые не ошибки, — News без получателя, результат, который Router не обработал.
 * Приложение задаёт его в корне композиции через `LocalStrataScreenLogger`.
 */
public fun interface StrataScreenLogger {

    public fun warn(message: String)
}
