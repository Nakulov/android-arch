package io.github.nakulov.strata.core.actor

import io.github.nakulov.strata.core.action.Action
import kotlinx.coroutines.flow.Flow

/**
 * Обработчик действия типа [A] — класс для тяжёлой логики; простую пишут лямбдой `on<A>(…)` в [Actor].
 * Ошибку потока решает [onError]: Effect идёт в очередь фичи, `null` — исключение пробрасывается, приложение
 * падает. Отмена корутины в [onError] не попадает.
 */
public abstract class Handler<A : Action, in STATE, out EFFECT : Any>(
    public val strategy: Strategy,
) {

    public abstract fun handle(action: A, state: STATE): Flow<EFFECT>

    public abstract fun onError(action: A, error: Throwable): EFFECT?
}
