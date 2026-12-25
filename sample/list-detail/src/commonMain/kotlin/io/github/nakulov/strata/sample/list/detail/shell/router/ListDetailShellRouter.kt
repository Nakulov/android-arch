package io.github.nakulov.strata.sample.list.detail.shell.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.list.detail.shell.view.ListDetailShellActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router оболочки: Navigator записи-контейнера выбирает вкладку; повторный выбор активной снимает её стек до списка.
internal class ListDetailShellRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<ListDetailShellNavigation, ListDetailShellActions>(
    navigationClass = ListDetailShellNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: ListDetailShellNavigation) {
        when (news) {
            is ListDetailShellNavigation.SelectTab -> navigator.execute(NavigationCommand.SelectStack(stack = news.tab))
        }
    }
}
