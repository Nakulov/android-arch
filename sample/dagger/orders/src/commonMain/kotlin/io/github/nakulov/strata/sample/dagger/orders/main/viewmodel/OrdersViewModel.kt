package io.github.nakulov.strata.sample.dagger.orders.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.OrdersFeature
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersAction
import io.github.nakulov.strata.sample.dagger.orders.main.router.OrdersRouter
import io.github.nakulov.strata.sample.dagger.orders.main.view.OrdersActions
import io.github.nakulov.strata.sample.dagger.orders.main.view.model.OrdersViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class OrdersViewModel
@Inject constructor(
    private val feature: OrdersFeature,
) : StrataViewModel<OrdersViewState, NoEvents, OrdersActions, OrdersRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    OrdersActions {

    override val viewState: StateFlow<OrdersViewState> = viewStateOf(feature) { state ->
        OrdersViewState(orders = state.orders)
    }

    override val actions: OrdersActions
        get() = this

    // Подписка, а не разовая загрузка: заказ оформляют в другом стеке, а оплачивают в другой Activity или окне.
    override fun onCreate() {
        feature.accept(OrdersAction.Observe)
    }

    override fun pay(orderId: Long) {
        feature.accept(OrdersAction.OpenPayment(orderId = orderId))
    }
}
