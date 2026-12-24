package io.github.nakulov.strata.core.processor

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.news.News

/**
 * Регистрирует реакции внутри блока [createReactions].
 *
 * @param STATE тип состояния фичи
 * @param EFFECT тип Effect фичи
 * @param ACTION тип действий фичи
 * @param NEWS тип News фичи; наследник [News]
 * @property processor процессор, в который попадают реакции
 */
public class ReactionBuilder<STATE, EFFECT : Any, ACTION : Action, NEWS : News> internal constructor(
    @PublishedApi
    internal val processor: ReactionProcessor<STATE, EFFECT, ACTION, NEWS>,
) {

    /**
     * Регистрирует реакцию на Effect [E].
     *
     * ### Пример
     * ```
     * on<SearchEffect.Failed> { _, _ -> out(SearchNews.ShowError) }
     * ```
     *
     * @param E класс Effect; его наследники сюда попадают
     * @param reactionConsumer по Effect и состоянию вызывает команды [ReactionScope]; ни одной — реакции нет
     * @throws IllegalArgumentException если реакция для [E] уже есть
     */
    public inline fun <reified E : EFFECT> on(
        noinline reactionConsumer: ReactionScope<ACTION, NEWS>.(E, STATE) -> Unit,
    ) {
        processor.register(E::class, reactionConsumer) { effect -> effect as? E }
    }
}
