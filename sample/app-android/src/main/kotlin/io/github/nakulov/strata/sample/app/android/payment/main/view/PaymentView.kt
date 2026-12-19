package io.github.nakulov.strata.sample.app.android.payment.main.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.sample.app.android.payment.main.view.model.PaymentViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val BAR_PADDING = 8
private const val ORDER_PREFIX = "Заказ №"
private const val PAY = "Оплатить"
private const val CANCEL = "Отменить"

// View Activity оплаты: панель заказа, свой стек под ней.
internal class PaymentView(
    private val holder: NavigationHolder,
) : StrataView<PaymentViewState, NoEvents, PaymentActions>() {

    @Composable
    override fun Content(state: PaymentViewState, actions: PaymentActions) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.background(Color.LightGray)
                    .padding(all = BAR_PADDING.dp),
                horizontalArrangement = Arrangement.spacedBy(BAR_PADDING.dp),
            ) {
                BasicText(text = ORDER_PREFIX + state.orderId)
                BasicText(text = PAY, modifier = Modifier.clickable { actions.pay() })
                BasicText(text = CANCEL, modifier = Modifier.clickable { actions.cancel() })
            }
            StrataNavHost(holder, modifier = Modifier.weight(weight = 1f))
        }
    }
}
