package io.github.nakulov.strata.core

/**
 * Чистая реакция на Effect после Reducer — по новому состоянию: список [Reaction] — News наружу
 * и внутренние действия.
 */
public fun interface PostProcessor<in STATE, in EFFECT : Any, out ACTION : Action, out NEWS : Any> {

    public fun process(stateAfter: STATE, effect: EFFECT): List<Reaction<ACTION, NEWS>>
}
