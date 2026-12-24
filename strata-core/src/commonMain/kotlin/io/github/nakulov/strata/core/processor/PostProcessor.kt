package io.github.nakulov.strata.core.processor

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.news.News

/**
 * Реагирует на Effect после того, как [io.github.nakulov.strata.core.Reducer] изменил состояние.
 *
 * ### Когда
 * Реакции нужно новое состояние, или она следует за его изменением: сообщить о результате, продолжить работу другим
 * действием. Если нужно прежнее состояние или новое не важно, подходит [PreProcessor].
 *
 * ### Как работает
 * Функция чистая. Исключение не перехватывается и роняет приложение.
 *
 * Процессор создаёт [createReactions], а в своём файле он наследует [ReactionProcessor]. Реализация интерфейса
 * напрямую нужна, когда реакция не зависит от типа Effect.
 *
 * ### Пример
 * ```
 * postProcessor = createReactions {
 *     on<SearchEffect.Failed> { _, _ -> out(SearchNews.ShowError) }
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
     * @param state состояние после изменения
     * @param effect что произошло
     * @return реакции по порядку отправки; пустой список — реакции нет
     */
    public fun process(state: STATE, effect: EFFECT): List<Reaction<ACTION, NEWS>>
}
