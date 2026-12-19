package io.github.nakulov.strata.sample.windows.page.feature.page

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.sample.windows.handler.PassThroughHandler
import io.github.nakulov.strata.sample.windows.page.feature.page.model.PageAction
import io.github.nakulov.strata.sample.windows.page.feature.page.model.PageState

internal class PageActor : Actor<PageAction, PageState, PageAction>() {

    init {
        handle(PassThroughHandler<PageAction.OpenNext>())
    }
}
