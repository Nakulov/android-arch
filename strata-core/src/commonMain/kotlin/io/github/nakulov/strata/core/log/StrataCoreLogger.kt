package io.github.nakulov.strata.core.log

/**
 * Принимает предупреждения фичи: о том, что не роняет приложение, но похоже на ошибку в его коде. Пример —
 * действие, отправленное после отмены scope фичи. Передаётся в `Feature.start`.
 */
public fun interface StrataCoreLogger {

    /**
     * Принимает одно предупреждение. Вызывается с того потока, где оно возникло.
     *
     * @param message готовый текст для разработчика
     */
    public fun warn(message: String)
}
