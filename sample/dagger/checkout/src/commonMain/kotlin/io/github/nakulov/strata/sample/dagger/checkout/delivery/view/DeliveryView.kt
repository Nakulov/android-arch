package io.github.nakulov.strata.sample.dagger.checkout.delivery.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.dagger.checkout.delivery.view.model.DeliveryViewState
import io.github.nakulov.strata.sample.dagger.checkout.main.view.createDeliveryTitle
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val SCREEN_PADDING = 16
private const val CLOSE = "Отмена"
private const val NEXT = "Дальше"

internal class DeliveryView
@Inject constructor() : StrataView<DeliveryViewState, NoEvents, DeliveryActions>() {

    @Composable
    override fun Content(state: DeliveryViewState, actions: DeliveryActions) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(all = SCREEN_PADDING.dp)) {
                DeliveryModel.entries
                    .forEach { delivery ->
                        DeliveryItem(
                            delivery,
                            isSelected = delivery == state.selected,
                            onClickAction = { actions.select(delivery) },
                        )
                    }
                Row {
                    TextButton(onClick = { actions.close() }) { Text(text = CLOSE) }
                    Button(onClick = { actions.goNext() }) { Text(text = NEXT) }
                }
            }
        }
    }

    @Composable
    private fun DeliveryItem(
        delivery: DeliveryModel,
        isSelected: Boolean,
        onClickAction: () -> Unit,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .selectable(
                    selected = isSelected,
                    role = Role.RadioButton,
                    onClick = onClickAction,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Нажимается вся строка, поэтому у самого переключателя обработчика нет.
            RadioButton(selected = isSelected, onClick = null)
            Text(text = createDeliveryTitle(delivery), modifier = Modifier.padding(all = SCREEN_PADDING.dp))
        }
    }
}
