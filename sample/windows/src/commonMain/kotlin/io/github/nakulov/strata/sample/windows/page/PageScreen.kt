package io.github.nakulov.strata.sample.windows.page

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.navigation.log.StrataNavigationLogger
import io.github.nakulov.strata.sample.windows.page.feature.page.PageFeature
import io.github.nakulov.strata.sample.windows.page.router.PageRoute
import io.github.nakulov.strata.sample.windows.page.router.PageRouter
import io.github.nakulov.strata.sample.windows.page.view.PageActions
import io.github.nakulov.strata.sample.windows.page.view.PageView
import io.github.nakulov.strata.sample.windows.page.view.model.PageViewState
import io.github.nakulov.strata.sample.windows.page.viewmodel.PageViewModel
import io.github.nakulov.strata.screen.host.StrataScreen
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

// pageLogger — лог приложения для очистки страниц; logger в createRouter — лог библиотеки.
internal class PageScreen(
    private val route: PageRoute,
    private val pageLogger: StrataNavigationLogger,
) : StrataScreen<PageViewState, NoEvents, PageActions, PageRouter, PageViewModel>(
    viewModelClass = PageViewModel::class,
) {

    override val view: StrataView<PageViewState, NoEvents, PageActions> = PageView()

    override fun createViewModel(): PageViewModel {
        return PageViewModel(
            number = route.number,
            feature = PageFeature(route.number),
            logger = pageLogger,
        )
    }

    override fun createRouter(navigator: Navigator, logger: StrataScreenLogger): PageRouter {
        return PageRouter(navigator, logger)
    }
}
