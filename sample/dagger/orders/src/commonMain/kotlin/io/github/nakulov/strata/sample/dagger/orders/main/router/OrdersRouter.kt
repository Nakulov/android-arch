package io.github.nakulov.strata.sample.dagger.orders.main.router

import io.github.nakulov.strata.navigation.holder.Navigator
import io.github.nakulov.strata.sample.dagger.orders.main.view.OrdersActions
import io.github.nakulov.strata.sample.dagger.payment.api.PaymentOpener
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import javax.inject.Inject

// Чем открывается оплата — отдельной Activity или окном, решает приложение: Router у платформ один.
internal class OrdersRouter
@Inject constructor(
    private val navigator: Navigator,
    private val paymentOpener: PaymentOpener,
    logger: StrataScreenLogger,
) : Router<OrdersNavigation, OrdersActions>(navigationClass = OrdersNavigation::class, logger) {

    override fun onNavigation(news: OrdersNavigation) {
        when (news) {
            is OrdersNavigation.OpenPayment -> paymentOpener.open(navigator, news.orderId)
        }
    }
}
