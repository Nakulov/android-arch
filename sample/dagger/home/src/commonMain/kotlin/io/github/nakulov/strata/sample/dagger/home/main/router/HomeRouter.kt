package io.github.nakulov.strata.sample.dagger.home.main.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.home.main.view.HomeActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import javax.inject.Inject

// Повторный выбор открытого раздела снимает его стек до первого экрана: так работает SelectStack.
internal class HomeRouter
@Inject constructor(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<HomeNavigation, HomeActions>(navigationClass = HomeNavigation::class, logger) {

    override fun onNavigation(news: HomeNavigation) {
        when (news) {
            is HomeNavigation.SelectSection -> navigator.execute(NavigationCommand.SelectStack(stack = news.route))
        }
    }
}
