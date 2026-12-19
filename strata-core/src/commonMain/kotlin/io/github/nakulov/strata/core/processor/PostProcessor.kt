package io.github.nakulov.strata.core.processor

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.news.News

/**
 * Реагирует на Effect после того, как [io.github.nakulov.strata.core.Reducer] изменил состояние.
 *
 * ### Когда
 * После Effect нужно сообщить что-то наружу или продолжить работу другим действием. Если реакция зависит от прежнего
 * состояния, подходит [PreProcessor].
 *
 * ### Как работает
 * Функция чистая. Исключение не перехватывается и роняет приложение.
 *
 * ### Пример
 * ```
 * object SearchPostProcessor : PostProcessor<SearchState, SearchEffect, SearchAction, SearchNews> {
 *
 *     override fun process(stateAfter: SearchState, effect: SearchEffect): List<Reaction<SearchAction, SearchNews>> {
 *         return when (effect) {
 *             is SearchEffect.Found -> emptyList()
 *             is SearchEffect.Failed -> listOf(Reaction.Out(news = SearchNews.ShowError))
 *         }
 *     }
 * }
 * ```
 *
 * @param STATE тип состояния фичи
 * @param EFFECT тип Effect фичи
 * @param ACTION тип действий фичи
 * @param NEWS тип News фичи; наследник [News]
 */
public fun interface PostProcessor<in STATE, in EFFECT : Any, out ACTION : Action, out NEWS : News> {

    /**
     * Возвращает реакции на Effect.
     *
     * @param stateAfter состояние после изменения
     * @param effect что произошло
     * @return реакции по порядку отправки; пустой список — реакции нет
     */
    public fun process(stateAfter: STATE, effect: EFFECT): List<Reaction<ACTION, NEWS>>
}
