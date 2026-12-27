package io.github.nakulov.strata.sample.dagger.payment.main.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.sample.dagger.payment.main.view.model.UnpaidViewState
import io.github.nakulov.strata.sample.dagger.payment.title.createOrderTitle
import io.github.nakulov.strata.sample.dagger.payment.title.createSessionTitle
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val SCREEN_PADDING = 16
private const val TITLE = "Касса"
private const val NO_ORDERS = "Неоплаченных заказов нет"

internal class UnpaidView
@Inject constructor() : StrataView<UnpaidViewState, NoEvents, UnpaidActions>() {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(state: UnpaidViewState, actions: UnpaidActions) {
        val orders = state.orders
        Scaffold(topBar = { TopAppBar(title = { Text(text = TITLE) }) }) { padding ->
            Column(modifier = Modifier.padding(padding)) {
                PaddedText(text = createSessionTitle(state.sessionId))
                if (orders.isEmpty()) {
                    PaddedText(text = NO_ORDERS)
                } else {
                    OrderList(orders, actions)
                }
            }
        }
    }

    @Composable
    private fun OrderList(orders: List<OrderModel>, actions: UnpaidActions) {
        LazyColumn {
            items(orders, key = { order -> order.id }) { order ->
                PaddedText(
                    text = createOrderTitle(order),
                    modifier = Modifier.fillMaxWidth()
                        .clickable { actions.openOrder(order.id) },
                )
            }
        }
    }

    @Composable
    private fun PaddedText(text: String, modifier: Modifier = Modifier) {
        Text(text = text, modifier = modifier.padding(all = SCREEN_PADDING.dp))
    }
}
