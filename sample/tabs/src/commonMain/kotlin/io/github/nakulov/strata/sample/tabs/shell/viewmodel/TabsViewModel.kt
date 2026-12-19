package io.github.nakulov.strata.sample.tabs.shell.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.TabsFeature
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabsAction
import io.github.nakulov.strata.sample.tabs.shell.router.TabsRouter
import io.github.nakulov.strata.sample.tabs.shell.view.TabsActions
import io.github.nakulov.strata.sample.tabs.shell.view.model.TabsViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class TabsViewModel(
    private val feature: TabsFeature,
) : StrataViewModel<TabsViewState, NoEvents, TabsActions, TabsRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    TabsActions {

    override val viewState: StateFlow<TabsViewState> = viewStateOf(feature) { state ->
        TabsViewState(
            titles = state.tabs
                .associate { item -> item.route to item.title },
        )
    }

    override val actions: TabsActions
        get() = this

    override fun selectTab(tab: Route) {
        feature.accept(TabsAction.Select(tab = tab))
    }
}
