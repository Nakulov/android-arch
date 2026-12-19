package io.github.nakulov.strata.sample.tabs.page.feature.page

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.PassThroughHandler
import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageAction
import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageState

// Пример без загрузки: Effect — само действие.
internal class PageActor : Actor<PageAction, PageState, PageAction>() {

    init {
        handle<PageAction.Increment>(PassThroughHandler())
        handle<PageAction.OpenDeeper>(PassThroughHandler())
        handle<PageAction.OpenNote>(PassThroughHandler())
    }
}
