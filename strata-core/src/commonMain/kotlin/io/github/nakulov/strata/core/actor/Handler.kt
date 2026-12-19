package io.github.nakulov.strata.core.actor

import io.github.nakulov.strata.core.action.Action
import kotlinx.coroutines.flow.Flow

/**
 * Обработчик одного действия отдельным классом.
 *
 * ### Когда
 * Логика большая, у неё свои зависимости или её удобно проверять отдельно от [Actor]. Короткую логику проще
 * зарегистрировать лямбдой `on`.
 *
 * ### Как работает
 * [Actor] вызывает [handle] и отправляет фиче каждый Effect потока. Исключение из [handle] или из потока попадает в
 * [onError]. Отмена корутины ошибкой не считается.
 *
 * ### Пример
 * ```
 * class QueryHandler(
 *     private val repository: SearchRepository,
 * ) : Handler<SearchAction.Query, SearchState, SearchEffect>(Strategy.Latest) {
 *
 *     override fun handle(action: SearchAction.Query, state: SearchState): Flow<SearchEffect> {
 *         return repository.search(action.text)
 *             .map { results -> SearchEffect.Found(results) }
 *     }
 *
 *     override fun onError(action: SearchAction.Query, error: Throwable): SearchEffect = SearchEffect.Failed(error)
 * }
 * ```
 *
 * @param A тип действия
 * @param STATE тип состояния фичи
 * @param EFFECT тип Effect фичи
 * @property strategy что делать с новым действием, пока выполняется предыдущее
 */
public abstract class Handler<A : Action, in STATE, out EFFECT : Any>(
    public val strategy: Strategy,
) {

    /**
     * Обрабатывает действие.
     *
     * @param action действие
     * @param state состояние на момент, когда фича взяла действие из очереди; дальнейшие изменения сюда не приходят
     * @return поток Effect; пустой — действие ничего не меняет
     */
    public abstract fun handle(action: A, state: STATE): Flow<EFFECT>

    /**
     * Переводит ошибку обработки в Effect. Effect, отправленные до ошибки, остаются в силе.
     *
     * @param action действие, на котором произошла ошибка
     * @param error исключение из [handle] или из его потока; таймаут `withTimeout` — тоже ошибка
     * @return Effect об ошибке; `null` — ошибка не ожидалась, исключение пробрасывается и роняет приложение
     */
    public abstract fun onError(action: A, error: Throwable): EFFECT?
}
