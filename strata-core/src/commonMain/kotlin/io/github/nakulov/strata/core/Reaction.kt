package io.github.nakulov.strata.core

/**
 * Реакция Processor на Effect: [Out] — News за границу фичи, [Next] — внутреннее действие обратно в её Actor.
 */
public sealed interface Reaction<out ACTION : Action, out NEWS : Any> {

    /**
     * News за границу фичи: навигация, View, другие фичи.
     */
    public data class Out<out NEWS : Any>(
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
