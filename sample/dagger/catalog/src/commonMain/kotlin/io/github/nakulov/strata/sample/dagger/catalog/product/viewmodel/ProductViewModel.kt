package io.github.nakulov.strata.sample.dagger.catalog.product.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.ProductFeature
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductAction
import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class ProductViewModel
@Inject constructor(
    private val feature: ProductFeature,
) : StrataViewModel<ProductViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<ProductViewState> = viewStateOf(feature) { state ->
        ProductViewState(product = state.product)
    }

    override val actions: NoActions = NoActions

    override fun onCreate() {
        feature.accept(ProductAction.Load)
    }
}
