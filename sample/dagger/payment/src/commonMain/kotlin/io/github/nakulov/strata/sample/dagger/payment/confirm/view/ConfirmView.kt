package io.github.nakulov.strata.sample.dagger.payment.confirm.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.sample.dagger.payment.confirm.view.model.ConfirmViewState
import io.github.nakulov.strata.sample.dagger.payment.title.createOrderTitle
import io.github.nakulov.strata.sample.dagger.payment.title.createSessionTitle
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val SCREEN_PADDING = 16
private const val PAY = "Оплатить"
private const val PAID = "Оплачено"
private const val BACK = "Назад"

internal class ConfirmView
@Inject constructor() : StrataView<ConfirmViewState, NoEvents, ConfirmActions>() {

    @Composable
    override fun Content(state: ConfirmViewState, actions: ConfirmActions) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(all = SCREEN_PADDING.dp)) {
                Text(text = createSessionTitle(state.sessionId))
                state.order
                    ?.let { order -> Order(order, actions) }
                if (state.isBackShown) {
                    TextButton(onClick = { actions.close() }) { Text(text = BACK) }
                }
            }
        }
    }

    @Composable
    private fun Order(order: OrderModel, actions: ConfirmActions) {
        Text(text = createOrderTitle(order))
        if (order.isPaid) {
            Text(text = PAID)
        } else {
            Button(onClick = { actions.pay() }) { Text(text = PAY) }
        }
    }
}
