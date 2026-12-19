package io.github.nakulov.strata.screen.log

/**
 * Принимает предупреждения экрана и его фич: о том, что не роняет приложение, но похоже на ошибку в его коде. Примеры
 * — News без получателя или результат, который Router не обработал. Задаётся через [LocalStrataScreenLogger].
 */
public fun interface StrataScreenLogger {

    /**
     * Принимает одно предупреждение. Вызывается с того потока, где оно возникло.
     *
     * @param message готовый текст для разработчика
     */
    public fun warn(message: String)
}
