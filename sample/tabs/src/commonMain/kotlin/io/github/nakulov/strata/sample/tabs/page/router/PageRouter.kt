package io.github.nakulov.strata.sample.tabs.page.router

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.tabs.note.router.NoteRoute
import io.github.nakulov.strata.sample.tabs.page.view.PageActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router страницы: следующая страница и заметка ложатся в стек её вкладки.
internal class PageRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<PageNavigation, PageActions>(
    navigationClass = PageNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: PageNavigation) {
        when (news) {
            is PageNavigation.OpenPage -> push(PageRoute(title = news.title, depth = news.depth))
            is PageNavigation.OpenNote -> push(NoteRoute)
        }
    }

    private fun push(route: Route) {
        navigator.execute(NavigationCommand.Push(route = route))
    }
}
