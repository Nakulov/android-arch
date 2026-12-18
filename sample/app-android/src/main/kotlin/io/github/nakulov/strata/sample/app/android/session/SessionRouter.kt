package io.github.nakulov.strata.sample.app.android.session

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.sample.app.android.navigation.DemoRoute
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router Activity: записи стека у неё нет — команды идут корню держателя.
class SessionRouter(
    private val holder: NavigationHolder,
    private val paymentLauncher: PaymentLauncher,
    logger: StrataScreenLogger,
) : Router<SessionNavigation, SessionActions>(
    navigationClass = SessionNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: SessionNavigation) {
        when (news) {
            is SessionNews.OpenHome -> holder.execute(NavigationCommand.NewStack(routes = listOf(DemoRoute.Home)))
            is SessionNews.OpenLogin -> holder.execute(NavigationCommand.NewStack(routes = listOf(DemoRoute.Login)))
            is SessionNews.OpenPayment -> paymentLauncher.open(news.orderId)
        }
    }
}
