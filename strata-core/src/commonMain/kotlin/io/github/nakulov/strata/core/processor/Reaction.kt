package io.github.nakulov.strata.core.processor

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Internal
import io.github.nakulov.strata.core.action.requireSingleMarker
import io.github.nakulov.strata.core.news.News

/**
 * Реакция процессора на Effect: сообщение наружу [Out] или следующее действие фичи [Next].
 *
 * @param ACTION тип действий фичи
 * @param NEWS тип News фичи; наследник [News]
 */
public sealed interface Reaction<out ACTION : Action, out NEWS : News> {

    /**
     * Отправляет News наружу: владелец фичи получает её из `Feature.news`.
     *
     * @param NEWS тип News фичи; наследник [News]
     * @property news сообщение
     */
    public data class Out<out NEWS : News>(
        public val news: NEWS,
    ) : Reaction<Nothing, NEWS>

    /**
     * Отправляет фиче следующее действие. Оно встаёт в конец очереди, после уже принятых.
     *
     * [io.github.nakulov.strata.core.action.Wish] здесь не компилируется: его отправляют только снаружи.
     *
     * @param ACTION тип действия
     * @property action действие
     * @throws IllegalArgumentException если действие помечено и [Internal], и
     * [io.github.nakulov.strata.core.action.Wish]
     */
    public data class Next<out ACTION : Internal>(
        public val action: ACTION,
    ) : Reaction<ACTION, Nothing> {

        init {
            action.requireSingleMarker()
        }
    }
}
