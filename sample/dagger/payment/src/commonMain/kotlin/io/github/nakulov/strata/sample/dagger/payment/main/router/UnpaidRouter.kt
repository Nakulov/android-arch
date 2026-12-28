package io.github.nakulov.strata.sample.dagger.payment.main.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmRoute
import io.github.nakulov.strata.sample.dagger.payment.main.view.UnpaidActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import javax.inject.Inject

internal class UnpaidRouter
@Inject constructor(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<UnpaidNavigation, UnpaidActions>(navigationClass = UnpaidNavigation::class, logger) {

    override fun onNavigation(news: UnpaidNavigation) {
        when (news) {
            is UnpaidNavigation.OpenConfirm -> openConfirm(news.orderId)
        }
    }

    private fun openConfirm(orderId: Long) {
        val route = ConfirmRoute(orderId = orderId, isOpenedFromList = true)
        navigator.execute(NavigationCommand.Push(route = route))
    }
}
