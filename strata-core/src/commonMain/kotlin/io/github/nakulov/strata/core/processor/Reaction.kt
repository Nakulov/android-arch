package io.github.nakulov.strata.core.processor

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Internal
import io.github.nakulov.strata.core.action.requireSingleMarker
import io.github.nakulov.strata.core.news.News

/**
 * Реакция Processor на Effect: [Out] — News за границу фичи, [Next] — внутреннее действие обратно в её Actor.
 */
public sealed interface Reaction<out ACTION : Action, out NEWS : News> {

    /**
     * News за границу фичи: навигация, View, другие фичи.
     */
    public data class Out<out NEWS : News>(
        public val news: NEWS,
    ) : Reaction<Nothing, NEWS>

    /**
     * Внутреннее действие: встаёт в конец очереди фичи после уже отправленных. Wish не компилируется — граница
     * [Internal]; действие с двумя маркерами — [IllegalArgumentException].
     */
    public data class Next<out ACTION : Internal>(
        public val action: ACTION,
    ) : Reaction<ACTION, Nothing> {

        init {
            action.requireSingleMarker()
        }
    }
}
