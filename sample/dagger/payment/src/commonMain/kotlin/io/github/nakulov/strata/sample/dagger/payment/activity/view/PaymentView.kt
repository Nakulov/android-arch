package io.github.nakulov.strata.sample.dagger.payment.activity.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.sample.dagger.payment.activity.view.model.PaymentViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StackSlot
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val ORDER_PREFIX = "Заказ №"
private const val CLOSE = "Закрыть"

// Панель PaymentActivity и стек кассы под ней. Лежит в commonMain ради UI-тестов: они есть только на desktop.
internal class PaymentView
@Inject constructor(
    private val stack: StackSlot,
) : StrataView<PaymentViewState, NoEvents, PaymentActions>() {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(state: PaymentViewState, actions: PaymentActions) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(text = ORDER_PREFIX + state.orderId) },
                actions = { TextButton(onClick = { actions.close() }) { Text(text = CLOSE) } },
            )
            stack.Content(modifier = Modifier.weight(weight = 1f))
        }
    }
}
