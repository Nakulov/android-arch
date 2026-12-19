package io.github.nakulov.strata.core.processor

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.news.News

/**
 * Реагирует на Effect до того, как [io.github.nakulov.strata.core.Reducer] изменил состояние.
 *
 * ### Когда
 * Реакция зависит от прежнего состояния: например, News нужна, только если список был пуст. По новому состоянию
 * реагирует [PostProcessor].
 *
 * ### Как работает
 * Функция чистая. Исключение не перехватывается и роняет приложение.
 *
 * ### Пример
 * ```
 * object SearchPreProcessor : PreProcessor<SearchState, SearchEffect, SearchAction, SearchNews> {
 *
 *     override fun process(stateBefore: SearchState, effect: SearchEffect): List<Reaction<SearchAction, SearchNews>> {
 *         val isFirstFound = effect is SearchEffect.Found && !stateBefore.hasResults
 *         return if (isFirstFound) listOf(Reaction.Out(news = SearchNews.FirstFound)) else emptyList()
 *     }
 * }
 * ```
 *
 * @param STATE тип состояния фичи
 * @param EFFECT тип Effect фичи
 * @param ACTION тип действий фичи
 * @param NEWS тип News фичи; наследник [News]
 */
public fun interface PreProcessor<in STATE, in EFFECT : Any, out ACTION : Action, out NEWS : News> {

    /**
     * Возвращает реакции на Effect.
     *
     * @param stateBefore состояние до изменения
     * @param effect что произошло
     * @return реакции по порядку отправки; пустой список — реакции нет
     */
    public fun process(stateBefore: STATE, effect: EFFECT): List<Reaction<ACTION, NEWS>>
}
