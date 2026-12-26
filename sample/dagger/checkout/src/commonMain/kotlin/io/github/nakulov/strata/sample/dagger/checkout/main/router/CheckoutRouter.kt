package io.github.nakulov.strata.sample.dagger.checkout.main.router

import io.github.nakulov.strata.navigation.command.IfExists
import io.github.nakulov.strata.navigation.command.NavigationCommand
import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.checkout.api.model.CheckoutResult
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import io.github.nakulov.strata.screen.view.NoActions
import javax.inject.Inject

// Переходы всех шагов ведёт контейнер: OnChild — внутри оформления, Pop — закрыть его целиком.
internal class CheckoutRouter
@Inject constructor(
    private val navigator: Navigator,
    logger: StrataScreenLogger,
) : Router<CheckoutNavigation, NoActions>(navigationClass = CheckoutNavigation::class, logger) {

    override fun onNavigation(news: CheckoutNavigation) {
        val command = when (news) {
            // PopTo: контейнер после первого нажатия остаётся на вершине, и второе положило бы ещё один такой же шаг.
            is CheckoutNavigation.OpenReview -> NavigationCommand.OnChild(
                command = NavigationCommand.Push(route = ReviewRoute, ifExists = IfExists.PopTo),
            )

            is CheckoutNavigation.ReturnToDelivery -> NavigationCommand.OnChild(command = NavigationCommand.Pop())

            is CheckoutNavigation.Finished -> NavigationCommand.Pop(result = CheckoutResult)

            is CheckoutNavigation.Closed -> NavigationCommand.Pop()
        }
        navigator.execute(command)
    }
}
