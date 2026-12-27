package io.github.nakulov.strata.sample.dagger.payment.confirm.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.payment.confirm.view.ConfirmActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import javax.inject.Inject

internal class ConfirmRouter
@Inject constructor(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<ConfirmNavigation, ConfirmActions>(navigationClass = ConfirmNavigation::class, logger) {

    override fun onNavigation(news: ConfirmNavigation) {
        when (news) {
            is ConfirmNavigation.Closed -> navigator.execute(NavigationCommand.Pop())
        }
    }
}
