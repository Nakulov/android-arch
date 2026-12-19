package io.github.nakulov.strata.navigation

/**
 * Маршрут экрана: какой экран открыть и с какими аргументами.
 *
 * ### Как работает
 * Аргументы экрана — поля маршрута. Класс помечен `@Serializable`, потому что стек экранов сохраняется на случай
 * убийства процесса. Поэтому в полях держат id, а не сами данные. Равенство маршрутов (`equals`) решает, открыт ли уже
 * такой экран.
 *
 * ### Пример
 * ```
 * @Serializable
 * @SerialName("found_item")
 * data class FoundItemRoute(
 *     @SerialName("id")
 *     val id: Long,
 * ) : Route
 * ```
 */
public interface Route
