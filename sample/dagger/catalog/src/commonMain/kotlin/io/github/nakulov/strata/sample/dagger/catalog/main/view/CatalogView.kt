package io.github.nakulov.strata.sample.dagger.catalog.main.view

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.dagger.catalog.main.view.model.CatalogViewState
import io.github.nakulov.strata.sample.dagger.products.api.model.ProductModel
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val CARD_MARGIN = 8
private const val CARD_PADDING = 16
private const val ORDERS = "Заказы"
private const val TITLE = "Каталог"

internal class CatalogView
@Inject constructor() : StrataView<CatalogViewState, NoEvents, CatalogActions>() {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(state: CatalogViewState, actions: CatalogActions) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = TITLE) },
                    actions = { TextButton(onClick = { actions.openOrders() }) { Text(text = ORDERS) } },
                )
            },
        ) { padding ->
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = padding) {
                items(state.products) { product -> ProductItem(product, actions) }
            }
        }
    }

    @Composable
    private fun ProductItem(product: ProductModel, actions: CatalogActions) {
        Card(
            onClick = { actions.openProduct(product.id) },
            modifier = Modifier.fillMaxWidth()
                .padding(all = CARD_MARGIN.dp),
        ) {
            Text(text = product.name, modifier = Modifier.padding(all = CARD_PADDING.dp))
        }
    }
}
