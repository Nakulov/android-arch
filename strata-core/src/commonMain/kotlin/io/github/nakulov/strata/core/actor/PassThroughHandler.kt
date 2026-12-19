package io.github.nakulov.strata.core.actor

import io.github.nakulov.strata.core.action.Action
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Готовый обработчик, который отдаёт в Effect само действие.
 *
 * ### Когда
 * Действию не нужны запросы и таймеры: состояние по нему меняет Reducer, а News отправляет Processor. Подходит, только
 * когда тип Effect фичи включает само действие. Для остальных случаев есть свой [Handler].
 *
 * ### Как работает
 * На каждое действие приходит ровно один Effect. Действия обрабатываются по очереди. Ошибка здесь не ожидается, поэтому
 * она не превращается в Effect, а роняет приложение.
 *
 * ### Пример
 * ```
 * class FilterActor : Actor<FilterAction, FilterState, FilterAction>() {
 *
 *     init {
 *         handle<FilterAction.Select>(PassThroughHandler())
 *         handle<FilterAction.Reset>(PassThroughHandler())
 *     }
 * }
 * ```
 *
 * @param A тип действия, он же тип Effect
 */
public class PassThroughHandler<A : Action> : Handler<A, Any?, A>(Strategy.Sequential) {

    override fun handle(action: A, state: Any?): Flow<A> {
        return flowOf(action)
    }

    override fun onError(action: A, error: Throwable): A? {
        return null
    }
}
