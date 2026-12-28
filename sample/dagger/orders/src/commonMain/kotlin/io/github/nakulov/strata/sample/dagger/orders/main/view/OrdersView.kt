package io.github.nakulov.strata.sample.dagger.orders.main.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.sample.dagger.orders.main.view.model.OrdersViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val SCREEN_PADDING = 16
private const val TITLE = "Заказы"
private const val NO_ORDERS = "Заказов пока нет"
private const val PAY = "Оплатить"

// В панели только заголовок: назад возвращает система.
internal class OrdersView
@Inject constructor(
    private val orderFormatter: OrderFormatter,
) : StrataView<OrdersViewState, NoEvents, OrdersActions>() {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(state: OrdersViewState, actions: OrdersActions) {
        val orders = state.orders
        Scaffold(topBar = { TopAppBar(title = { Text(text = TITLE) }) }) { padding ->
            if (orders.isEmpty()) {
                Text(
                    text = NO_ORDERS,
                    modifier = Modifier.padding(padding)
                        .padding(all = SCREEN_PADDING.dp),
                )
            } else {
                OrderList(
                    orders,
                    padding,
                    actions,
                )
            }
        }
    }

    @Composable
    private fun OrderList(
        orders: List<OrderModel>,
        padding: PaddingValues,
        actions: OrdersActions,
    ) {
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = padding) {
            items(orders) { order -> Order(order, actions) }
        }
    }

    @Composable
    private fun Order(order: OrderModel, actions: OrdersActions) {
        Column(modifier = Modifier.padding(all = SCREEN_PADDING.dp)) {
            Text(text = orderFormatter.createLine(order))
            if (!order.isPaid) {
                Button(onClick = { actions.pay(order.id) }) { Text(text = PAY) }
            }
        }
    }
}
