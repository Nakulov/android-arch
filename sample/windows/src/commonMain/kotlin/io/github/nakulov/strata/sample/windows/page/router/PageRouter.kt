package io.github.nakulov.strata.sample.windows.page.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.windows.page.view.PageActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router страницы: следующая страница — в том же окне.
internal class PageRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<PageNavigation, PageActions>(
    navigationClass = PageNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: PageNavigation) {
        when (news) {
            is PageNavigation.OpenPage -> openPage(news.number)
        }
    }

    private fun openPage(number: Int) {
        navigator.execute(NavigationCommand.Push(route = PageRoute(number = number)))
    }
}
