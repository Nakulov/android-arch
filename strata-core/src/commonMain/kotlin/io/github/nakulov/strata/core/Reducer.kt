package io.github.nakulov.strata.core

/**
 * Вычисляет состояние фичи: единственное место, где оно меняется.
 *
 * ### Как работает
 * Функция чистая: результат зависит только от параметров, побочных эффектов нет. Исключение не перехватывается и
 * роняет приложение.
 *
 * ### Пример
 * ```
 * object SearchReducer : Reducer<SearchState, SearchEffect> {
 *
 *     override fun reduce(state: SearchState, effect: SearchEffect): SearchState {
 *         return when (effect) {
 *             is SearchEffect.Found -> state.copy(results = effect.results)
 *             is SearchEffect.Failed -> state.copy(hasError = true)
 *         }
 *     }
 * }
 * ```
 *
 * @param STATE тип состояния фичи
 * @param EFFECT тип Effect фичи
 */
public fun interface Reducer<STATE, in EFFECT : Any> {

    /**
     * Вычисляет новое состояние по Effect.
     *
     * @param state состояние до Effect
     * @param effect что произошло
     * @return новое состояние; то же самое, если Effect его не меняет
     */
    public fun reduce(state: STATE, effect: EFFECT): STATE
}
