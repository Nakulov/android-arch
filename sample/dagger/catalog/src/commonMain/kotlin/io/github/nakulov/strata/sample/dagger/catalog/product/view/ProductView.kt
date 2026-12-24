package io.github.nakulov.strata.sample.dagger.catalog.product.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView
import javax.inject.Inject

private const val BACK = "Назад"
private const val SCREEN_PADDING = 16

internal class ProductView
@Inject constructor() : StrataView<ProductViewState, NoEvents, ProductActions>() {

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
        ) { padding ->
            Column(
                modifier = Modifier.padding(padding)
                    .padding(all = SCREEN_PADDING.dp),
            ) {
                Text(text = product.description)
            }
        }
    }
}
