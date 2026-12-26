package io.github.nakulov.strata.sample.dagger.checkout.main.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.nakulov.strata.navigation.host.containerPanel
import io.github.nakulov.strata.navigation.screen.ContainerScope
import io.github.nakulov.strata.sample.dagger.checkout.main.view.model.CheckoutViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.view.StrataContainerView
import javax.inject.Inject

private const val QUANTITY_SEPARATOR = " × "

// Что оформляют — в заголовке: он помечен containerPanel и стоит на месте, пока под ним сменяются шаги.
internal class CheckoutView
@Inject constructor() : StrataContainerView<CheckoutViewState, NoEvents, NoActions>() {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(
        scope: ContainerScope,
        state: CheckoutViewState,
        actions: NoActions,
    ) {
        Scaffold(
            topBar = { TopAppBar(title = { Title(state) }, modifier = Modifier.containerPanel(scope)) },
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                scope.Content()
            }
        }
    }

    @Composable
    private fun Title(state: CheckoutViewState) {
        state.productName
            ?.let { name -> Text(text = name + QUANTITY_SEPARATOR + state.quantity) }
    }
}
