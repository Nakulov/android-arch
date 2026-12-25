package io.github.nakulov.strata.sample.tabs.shell.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.tabs.shell.view.TabsActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router оболочки: Navigator записи-контейнера выбирает вкладку; повторный выбор активной снимает её стек до корня.
internal class TabsRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<TabsNavigation, TabsActions>(
    navigationClass = TabsNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: TabsNavigation) {
        when (news) {
            is TabsNavigation.SelectTab -> navigator.execute(NavigationCommand.SelectStack(stack = news.tab))
        }
    }
}
