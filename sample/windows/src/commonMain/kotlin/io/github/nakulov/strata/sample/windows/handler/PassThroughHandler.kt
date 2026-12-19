package io.github.nakulov.strata.sample.windows.handler

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.actor.Handler
import io.github.nakulov.strata.core.actor.Strategy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

// Демо без загрузки: Effect — само действие. Один обработчик на все экраны модуля.
internal class PassThroughHandler<A : Action> : Handler<A, Any, A>(strategy = Strategy.Sequential) {

    override fun handle(action: A, state: Any): Flow<A> {
        return flowOf(action)
    }

    // Без загрузки ошибок не ждём: null роняет приложение, а не прячет ошибку.
    override fun onError(action: A, error: Throwable): A? {
        return null
    }
}
