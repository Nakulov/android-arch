package io.github.nakulov.strata.sample.home.main.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.home.main.view.HomeActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router главного экрана: открывает пример; результатов от примеров экран не ждёт.
internal class HomeRouter(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<HomeNavigation, HomeActions>(
    navigationClass = HomeNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: HomeNavigation) {
        when (news) {
            is HomeNavigation.OpenRoute -> navigator.execute(NavigationCommand.Push(route = news.route))
        }
    }
}
