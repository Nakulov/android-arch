package io.github.nakulov.strata.core.test

import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.core.StrataTestApi
import io.github.nakulov.strata.core.action.Action
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Тестовый двойник [FeatureHandle]: записывает принятые Wish и отдаёт состояние, которое задал тест.
 *
 * ### Когда
 * Код под тестом получает чужую фичу как [FeatureHandle] и только читает её состояние или отправляет ей Wish.
 *
 * ### Как работает
 * Очереди и корутин нет: Wish попадает в [wishes] сразу при `accept`. Состояние само не меняется, его меняет
 * [setState].
 *
 * ### Пример
 * ```
 * val filter = FakeFeatureHandle<FilterAction, FilterState>(initial = FilterState())
 * val viewModel = SearchViewModel(filter)
 *
 * viewModel.resetFilter()
 *
 * filter.wishes shouldBe listOf(FilterAction.Reset)
 * ```
 *
 * @param ACTION тип действий фичи
 * @param STATE тип состояния фичи
 * @param initial состояние до первого [setState]
 */
@OptIn(StrataTestApi::class)
public class FakeFeatureHandle<ACTION : Action, STATE>(
    initial: STATE,
) : FeatureHandle<ACTION, STATE>() {

    override val state: StateFlow<STATE>

    /**
     * Принятые Wish по порядку. Каждое чтение возвращает новый список, прежний не меняется.
     */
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

    /**
     * Задаёт состояние, которое видит код под тестом.
     *
     * @param state новое значение [FeatureHandle.state]
     */
    public fun setState(state: STATE) {
        mutableState.value = state
    }
}
