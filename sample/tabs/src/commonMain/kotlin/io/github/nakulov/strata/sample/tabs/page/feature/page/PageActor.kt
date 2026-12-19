package io.github.nakulov.strata.sample.tabs.page.feature.page

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageAction
import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageState
import kotlinx.coroutines.flow.flowOf

// Пример без загрузки: Effect — само действие.
internal class PageActor : Actor<PageAction, PageState, PageAction>() {

    init {
        on<PageAction.Increment>(Strategy.Sequential, errorFunction = { _ -> null }) { action, _ -> flowOf(action) }
        on<PageAction.OpenDeeper>(Strategy.Sequential, errorFunction = { _ -> null }) { action, _ -> flowOf(action) }
        on<PageAction.OpenNote>(Strategy.Sequential, errorFunction = { _ -> null }) { action, _ -> flowOf(action) }
    }
}
