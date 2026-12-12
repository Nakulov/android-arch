package io.github.nakulov.strata.core

/**
 * Чистая реакция на Effect до Reducer — по состоянию до изменения: список [Reaction] — News наружу
 * и внутренние действия.
 */
public fun interface PreProcessor<in STATE, in EFFECT : Any, out ACTION : Action, out NEWS : Any> {

    public fun process(stateBefore: STATE, effect: EFFECT): List<Reaction<ACTION, NEWS>>
}
