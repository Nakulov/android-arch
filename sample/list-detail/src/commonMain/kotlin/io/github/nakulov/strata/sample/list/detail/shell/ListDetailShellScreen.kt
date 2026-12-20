package io.github.nakulov.strata.sample.list.detail.shell

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.ListDetailShellFeature
import io.github.nakulov.strata.sample.list.detail.shell.feature.shell.model.TabItem
import io.github.nakulov.strata.sample.list.detail.shell.router.ListDetailShellRouter
import io.github.nakulov.strata.sample.list.detail.shell.view.ListDetailShellActions
import io.github.nakulov.strata.sample.list.detail.shell.view.ListDetailShellView
import io.github.nakulov.strata.sample.list.detail.shell.view.model.ListDetailShellViewState
import io.github.nakulov.strata.sample.list.detail.shell.viewmodel.ListDetailShellViewModel
import io.github.nakulov.strata.screen.host.StrataContainerScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataContainerView

internal class ListDetailShellScreen(
    private val tabs: List<TabItem>,
) : StrataContainerScreen<
    ListDetailShellViewState,
    NoEvents,
    ListDetailShellActions,
    ListDetailShellRouter,
    ListDetailShellViewModel,
    >(
    viewModelClass = ListDetailShellViewModel::class,
) {

    override val view: StrataContainerView<ListDetailShellViewState, NoEvents, ListDetailShellActions> =
        ListDetailShellView()

    override fun createViewModel(): ListDetailShellViewModel {
        return ListDetailShellViewModel(ListDetailShellFeature(tabs))
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): ListDetailShellRouter {
        return ListDetailShellRouter(navigator, logger)
    }
}
