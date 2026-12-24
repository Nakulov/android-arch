package io.github.nakulov.strata.sample.dagger.catalog.product.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductEvent
import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductViewState
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val BACK = "Назад"
private const val DECREASE = "−"
private const val INCREASE = "+"
private const val ORDER = "Заказать"
private const val ORDERED = "Заказ оформлен"
private const val SCREEN_PADDING = 16

internal class ProductView
@Inject constructor() : StrataView<ProductViewState, ProductEvent, ProductActions>() {

    private val snackbars = SnackbarHostState()

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(state: ProductViewState, actions: ProductActions) {
        val product = state.product ?: return
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = product.name) },
                    navigationIcon = { TextButton(onClick = { actions.close() }) { Text(text = BACK) } },
                )
            },
            snackbarHost = { SnackbarHost(snackbars) },
        ) { padding ->
            Column(
                modifier = Modifier.padding(padding)
                    .padding(all = SCREEN_PADDING.dp),
            ) {
                Text(text = product.description)
                Quantity(state, actions)
                Button(onClick = { actions.order() }) { Text(text = ORDER) }
            }
        }
    }

    override suspend fun onEvent(event: ProductEvent) {
        when (event) {
            is ProductEvent.Ordered -> snackbars.showSnackbar(message = ORDERED)
        }
    }

    @Composable
    private fun Quantity(state: ProductViewState, actions: ProductActions) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { actions.decrease() }, enabled = state.canDecrease) { Text(text = DECREASE) }
            Text(
                text = state.quantity
                    .toString(),
            )
            TextButton(onClick = { actions.increase() }) { Text(text = INCREASE) }
        }
    }
}
