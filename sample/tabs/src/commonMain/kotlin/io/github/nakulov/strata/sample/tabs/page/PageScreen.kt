package io.github.nakulov.strata.sample.tabs.page

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.tabs.page.feature.page.PageFeature
import io.github.nakulov.strata.sample.tabs.page.router.PageRoute
import io.github.nakulov.strata.sample.tabs.page.router.PageRouter
import io.github.nakulov.strata.sample.tabs.page.view.PageActions
import io.github.nakulov.strata.sample.tabs.page.view.PageView
import io.github.nakulov.strata.sample.tabs.page.view.model.PageViewState
import io.github.nakulov.strata.sample.tabs.page.viewmodel.PageViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

internal class PageScreen(
    private val route: PageRoute,
) : StrataScreen<PageViewState, NoEvents, PageActions, PageRouter, PageViewModel>(
    viewModelClass = PageViewModel::class,
) {

    override val view: StrataView<PageViewState, NoEvents, PageActions> = PageView()

    override fun createViewModel(): PageViewModel {
        return PageViewModel(PageFeature(route.title, route.depth))
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): PageRouter {
        return PageRouter(navigator, logger)
    }
}
