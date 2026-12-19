package io.github.nakulov.strata.core.processor

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.news.News

/**
 * Чистая реакция на Effect до Reducer — по состоянию до изменения: список [Reaction] — News наружу
 * и внутренние действия.
 */
public fun interface PreProcessor<in STATE, in EFFECT : Any, out ACTION : Action, out NEWS : News> {

    public fun process(stateBefore: STATE, effect: EFFECT): List<Reaction<ACTION, NEWS>>
}
