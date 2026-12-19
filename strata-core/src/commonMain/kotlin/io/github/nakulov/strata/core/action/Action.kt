package io.github.nakulov.strata.core.action

/**
 * Действие фичи: то, что она умеет выполнять.
 *
 * ### Как работает
 * Действия фичи — один `sealed interface` от [Action]. Каждое действие помечено ровно одним маркером. [Wish]
 * приходит снаружи, [Internal] фича отправляет себе сама.
 *
 * ### Пример
 * ```
 * sealed interface SearchAction : Action {
 *
 *     data class Query(
 *         val text: String,
 *     ) : SearchAction, Wish
 *
 *     data object Retry : SearchAction, Internal
 * }
 * ```
 */
public interface Action

// Действие с двумя маркерами компилятор пропускает — проверка при отправке, всегда, не только в debug.
internal fun Action.requireSingleMarker() {
    require(!(this is Wish && this is Internal)) {
        "Действие помечено и Wish, и Internal: $this"
    }
}
