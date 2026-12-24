package io.github.nakulov.strata.core.processor

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.news.News

/**
 * Реагирует на Effect до того, как [io.github.nakulov.strata.core.Reducer] изменил состояние.
 *
 * ### Когда
 * Реакции нужно прежнее состояние: например, News нужна, только если список был пуст. Или новое состояние ей не
 * важно. По новому состоянию реагирует [PostProcessor].
 *
 * ### Как работает
 * Функция чистая. Исключение не перехватывается и роняет приложение.
 *
 * Процессор создаёт [createReactions], а в своём файле он наследует [ReactionProcessor]. Реализация интерфейса
 * напрямую нужна, когда реакция не зависит от типа Effect.
 *
 * ### Пример
 * ```
 * preProcessor = createReactions {
 *     on<SearchEffect.Found> { _, state ->
 *         if (!state.hasResults) {
 *             out(SearchNews.FirstFound)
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
public fun interface PreProcessor<in STATE, in EFFECT : Any, out ACTION : Action, out NEWS : News> {

    /**
     * Возвращает реакции на Effect.
     *
     * @param state состояние до изменения
     * @param effect что произошло
     * @return реакции по порядку отправки; пустой список — реакции нет
     */
    public fun process(state: STATE, effect: EFFECT): List<Reaction<ACTION, NEWS>>
}
