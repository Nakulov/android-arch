package io.github.nakulov.strata.sample.tabs.page.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.tabs.page.feature.page.PageFeature
import io.github.nakulov.strata.sample.tabs.page.feature.page.model.PageAction
import io.github.nakulov.strata.sample.tabs.page.router.PageRouter
import io.github.nakulov.strata.sample.tabs.page.view.PageActions
import io.github.nakulov.strata.sample.tabs.page.view.model.PageViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class PageViewModel(
    private val feature: PageFeature,
) : StrataViewModel<PageViewState, NoEvents, PageActions, PageRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    PageActions {

    override val viewState: StateFlow<PageViewState> = viewStateOf(feature) { state ->
        PageViewState(
            title = state.title,
            depth = state.depth,
            count = state.count,
        )
    }

    override val actions: PageActions
        get() = this

    override fun increment() {
        feature.accept(PageAction.Increment)
    }

    override fun openDeeper() {
        feature.accept(PageAction.OpenDeeper)
    }

    override fun openNote() {
        feature.accept(PageAction.OpenNote)
    }
}
