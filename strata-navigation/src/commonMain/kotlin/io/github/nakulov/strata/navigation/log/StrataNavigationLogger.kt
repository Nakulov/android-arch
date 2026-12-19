package io.github.nakulov.strata.navigation.log

/**
 * Принимает предупреждения навигации: о том, что не роняет приложение, но похоже на ошибку в его коде. Примеры —
 * отклонённая команда или результат, который никто не забрал.
 *
 * ### Пример
 * ```
 * rememberNavigationHolder(
 *     screens,
 *     start = SearchRoute,
 *     logger = StrataNavigationLogger { message -> appLog.warn(message) },
 * )
 * ```
 */
public fun interface StrataNavigationLogger {

    /**
     * Принимает одно предупреждение. Вызывается с того потока, где оно возникло.
     *
     * @param message готовый текст для разработчика
     */
    public fun warn(message: String)
}
