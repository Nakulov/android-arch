package io.github.nakulov.strata.sample.list.detail.shell.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.ListDetailShellFeature
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.ListDetailShellAction
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailShellRouter
import io.github.nakulov.strata.sample.list.detail.shell.view.ListDetailShellActions
import io.github.nakulov.strata.sample.list.detail.shell.view.model.ListDetailShellViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class ListDetailShellViewModel(
    private val feature: ListDetailShellFeature,
) : StrataViewModel<ListDetailShellViewState, NoEvents, ListDetailShellActions, ListDetailShellRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    ListDetailShellActions {

    override val viewState: StateFlow<ListDetailShellViewState> = viewStateOf(feature) { state ->
        ListDetailShellViewState(
            titles = state.tabs
                .associate { item -> item.route to item.title },
        )
    }

    override val actions: ListDetailShellActions
        get() = this

    override fun selectTab(tab: Route) {
        feature.accept(ListDetailShellAction.Select(tab = tab))
    }
}
