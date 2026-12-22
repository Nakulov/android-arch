package io.github.nakulov.strata.sample.session.main.router

import io.github.nakulov.strata.navigation.NavigationResult
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.sample.session.login.router.LoginRoute
import io.github.nakulov.strata.sample.session.main.view.SessionActions
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Router Activity: записи стека у неё нет — команды идут корню держателя, результаты экранов и Activity, открытых
// её Push, приходят в onResult. Главный экран передаёт приложение: модуль его экранов не знает.
class SessionRouter(
    private val holder: NavigationHolder,
    private val homeRoute: Route,
    logger: StrataScreenLogger,
) : Router<SessionNavigation, SessionActions>(
    navigationClass = SessionNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: SessionNavigation) {
        when (news) {
            is SessionNavigation.OpenHome -> openStack(homeRoute)
            is SessionNavigation.OpenLogin -> openStack(LoginRoute)
            is SessionNavigation.OpenPayment -> openPayment(news.orderId)
        }
    }

    override fun onResult(result: NavigationResult, actions: SessionActions) {
        if (result is PaymentResult) {
            actions.applyPayment(result.paidOrderId)
        } else {
            super.onResult(result, actions)
        }
    }

    private fun openStack(route: Route) {
        holder.execute(NavigationCommand.NewStack(routes = listOf(route)))
    }

    private fun openPayment(orderId: Long) {
        holder.execute(NavigationCommand.Push(route = PaymentRoute(orderId = orderId)))
    }
}
