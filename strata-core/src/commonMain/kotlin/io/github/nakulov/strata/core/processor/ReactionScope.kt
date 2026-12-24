package io.github.nakulov.strata.core.processor

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Internal
import io.github.nakulov.strata.core.news.News

/**
 * Команды реакции на Effect: [out] отправляет News наружу, [next] — следующее действие фиче.
 *
 * ### Как работает
 * Каждый вызов добавляет одну реакцию, порядок вызовов сохраняется. Ни одного вызова — реакции нет. Команды вызываются
 * внутри `on`: реакция, добавленная после его завершения, теряется.
 *
 * @param ACTION тип действий фичи
 * @param NEWS тип News фичи; наследник [News]
 * @param reactionConsumer получает каждую добавленную реакцию
 */
public class ReactionScope<in ACTION : Action, in NEWS : News> internal constructor(
    private val reactionConsumer: (Reaction<ACTION, NEWS>) -> Unit,
) {

    /**
     * Отправляет News наружу: владелец фичи получает её из `Feature.news`.
     *
     * @param news сообщение
     */
    public fun out(news: NEWS) {
        add(Reaction.Out(news = news))
    }

    internal fun add(reaction: Reaction<ACTION, NEWS>) {
        reactionConsumer(reaction)
    }
}

/**
 * Отправляет фиче следующее действие. Оно встаёт в конец очереди, после уже принятых.
 *
 * [io.github.nakulov.strata.core.action.Wish] здесь не компилируется: его отправляют только снаружи.
 *
 * @param ACTION тип действия
 * @param action действие
 * @throws IllegalArgumentException если действие помечено и [Internal], и
 * [io.github.nakulov.strata.core.action.Wish]
 */
public fun <ACTION : Internal> ReactionScope<ACTION, *>.next(action: ACTION) {
    add(Reaction.Next(action = action))
}
