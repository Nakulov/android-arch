package io.github.nakulov.strata.sample.dagger.orders.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.OrdersFeature
import io.github.nakulov.strata.sample.dagger.orders.main.feature.orders.model.OrdersAction
import io.github.nakulov.strata.sample.dagger.orders.main.view.model.OrdersViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class OrdersViewModel
@Inject constructor(
    private val feature: OrdersFeature,
) : StrataViewModel<OrdersViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<OrdersViewState> = viewStateOf(feature) { state ->
        OrdersViewState(orders = state.orders)
    }

    override val actions: NoActions = NoActions

    // Один раз при открытии: пока история открыта, новый заказ оформить негде.
    override fun onCreate() {
        feature.accept(OrdersAction.Load)
    }
}
