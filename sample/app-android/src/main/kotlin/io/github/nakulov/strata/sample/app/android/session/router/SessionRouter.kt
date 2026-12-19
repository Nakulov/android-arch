package io.github.nakulov.strata.sample.app.android.session.router

import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.sample.app.android.navigation.DemoRoute
import io.github.nakulov.strata.sample.app.android.session.view.SessionActions
import io.github.nakulov.strata.sample.session.login.router.LoginRoute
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
            is SessionNavigation.OpenHome -> holder.execute(NavigationCommand.NewStack(routes = listOf(DemoRoute.Home)))
            is SessionNavigation.OpenLogin -> holder.execute(NavigationCommand.NewStack(routes = listOf(LoginRoute)))
            is SessionNavigation.OpenPayment -> paymentLauncher.open(news.orderId)
        }
    }
}
