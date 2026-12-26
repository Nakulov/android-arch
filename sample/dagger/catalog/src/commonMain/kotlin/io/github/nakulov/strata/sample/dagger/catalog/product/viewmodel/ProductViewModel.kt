package io.github.nakulov.strata.sample.dagger.catalog.product.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.ProductFeature
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductAction
import io.github.nakulov.strata.sample.dagger.catalog.product.router.ProductRouter
import io.github.nakulov.strata.sample.dagger.catalog.product.view.ProductActions
import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductEvent
import io.github.nakulov.strata.sample.dagger.catalog.product.view.model.ProductViewState
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class ProductViewModel
@Inject constructor(
    private val feature: ProductFeature,
) : StrataViewModel<ProductViewState, ProductEvent, ProductActions, ProductRouter>(
    features = listOf(feature),
    eventClass = ProductEvent::class,
),
    ProductActions {

    override val viewState: StateFlow<ProductViewState> = viewStateOf(feature) { state ->
        ProductViewState(
            quantity = state.quantity,
            canDecrease = state.canDecrease,
            product = state.product,
        )
    }

    override val actions: ProductActions
        get() = this

    override fun onCreate() {
        feature.accept(ProductAction.Load)
    }

    override fun increase() {
        feature.accept(ProductAction.Increase)
    }

    override fun decrease() {
        feature.accept(ProductAction.Decrease)
    }

    override fun order() {
        feature.accept(ProductAction.Order)
    }

    override fun showOrdered() {
        feature.accept(ProductAction.ShowOrdered)
    }

    override fun close() {
        feature.accept(ProductAction.Close)
    }
}
