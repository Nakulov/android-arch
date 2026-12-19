package io.github.nakulov.strata.core.news

/**
 * Маркер News фичи: сообщения за её границу.
 *
 * ### Когда
 * Фиче нужно что-то сообщить тому, кто её запустил. Получателей ядро не знает: их типы объявляет тот, кто запускает
 * фичу.
 *
 * ### Пример
 * ```
 * sealed interface SearchNews : News {
 *
 *     data object FirstFound : SearchNews
 * }
 * ```
 */
public interface News
