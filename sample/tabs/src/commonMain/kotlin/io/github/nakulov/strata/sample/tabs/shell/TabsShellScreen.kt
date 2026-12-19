package io.github.nakulov.strata.sample.tabs.shell

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.TabsFeature
import io.github.nakulov.strata.sample.tabs.shell.feature.tabs.model.TabItem
import io.github.nakulov.strata.sample.tabs.shell.router.TabsRouter
import io.github.nakulov.strata.sample.tabs.shell.view.TabsActions
import io.github.nakulov.strata.sample.tabs.shell.view.TabsShellView
import io.github.nakulov.strata.sample.tabs.shell.view.model.TabsViewState
import io.github.nakulov.strata.sample.tabs.shell.viewmodel.TabsViewModel
import io.github.nakulov.strata.screen.host.StrataContainerScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataContainerView

internal class TabsShellScreen(
    private val tabs: List<TabItem>,
) : StrataContainerScreen<TabsViewState, NoEvents, TabsActions, TabsRouter, TabsViewModel>(
    viewModelClass = TabsViewModel::class,
) {

    override val view: StrataContainerView<TabsViewState, NoEvents, TabsActions> = TabsShellView()

    override fun createViewModel(): TabsViewModel {
        return TabsViewModel(TabsFeature(tabs))
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): TabsRouter {
        return TabsRouter(navigator, logger)
    }
}
