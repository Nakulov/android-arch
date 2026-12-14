package io.github.nakulov.strata.core

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.core.action.requireSingleMarker
import kotlinx.coroutines.flow.StateFlow

/**
 * Фича, как её видит шаг: состояние и приём Wish через [accept] — без запуска, News и сохранения.
 * Наследует `Feature`; тестовый двойник — `FakeFeatureHandle` из `strata-core-test`.
 */
@SubclassOptInRequired(StrataTestApi::class)
public abstract class FeatureHandle<in ACTION : Action, out STATE> {

    public abstract val state: StateFlow<STATE>

    protected abstract fun receive(action: ACTION)

    internal fun send(action: ACTION) {
        action.requireSingleMarker()
        receive(action)
    }
}

/**
 * Отправляет Wish в фичу. Internal-действие не компилируется: [W] — одновременно [Wish] и действие фичи;
 * действие с двумя маркерами — [IllegalArgumentException].
 */
public fun <W : Wish> FeatureHandle<W, *>.accept(wish: W) {
    send(wish)
}
