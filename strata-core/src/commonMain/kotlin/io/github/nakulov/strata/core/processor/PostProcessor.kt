package io.github.nakulov.strata.core.processor

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.news.News

/**
 * Чистая реакция на Effect после Reducer — по новому состоянию: список [Reaction] — News наружу
 * и внутренние действия.
 */
public fun interface PostProcessor<in STATE, in EFFECT : Any, out ACTION : Action, out NEWS : News> {

    public fun process(stateAfter: STATE, effect: EFFECT): List<Reaction<ACTION, NEWS>>
}
