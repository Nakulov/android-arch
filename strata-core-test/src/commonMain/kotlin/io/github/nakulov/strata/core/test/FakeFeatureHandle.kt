package io.github.nakulov.strata.core.test

import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.core.StrataTestApi
import io.github.nakulov.strata.core.action.Action
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Тестовый двойник [FeatureHandle] для шага, которому владелец отдал общую фичу: записывает принятые Wish
 * в [wishes] (снимок на момент чтения) и отдаёт состояние, заданное [setState]. Без очереди и scope — запись
 * сразу при `accept`.
 */
@OptIn(StrataTestApi::class)
public class FakeFeatureHandle<ACTION : Action, STATE>(
    initial: STATE,
) : FeatureHandle<ACTION, STATE>() {

    override val state: StateFlow<STATE>
    public val wishes: List<ACTION>
        get() = receivedWishes.toList()

    private val mutableState = MutableStateFlow(initial)
    private val receivedWishes = mutableListOf<ACTION>()

    // state объявлен выше приватных полей (KT-CLASS-5), а строится из них — присваивается после их инициализации.
    init {
        state = mutableState.asStateFlow()
    }

    override fun receive(action: ACTION) {
        receivedWishes += action
    }

    public fun setState(state: STATE) {
        mutableState.value = state
    }
}
