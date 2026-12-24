package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductAction
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductEffect
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductParams
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

// Dagger собирает части из двух мест: params — данные этого экрана, хранилища — зависимости приложения.
internal class ProductActor
@Inject constructor(
    private val params: ProductParams,
    private val products: ProductStorage,
    private val orders: OrderStorage,
) : Actor<ProductAction, ProductState, ProductEffect>() {

    init {
        // Данные в памяти: ошибка здесь — ошибка в коде, приложение падает.
        on<ProductAction.Load>(Strategy.Latest, errorFunction = { _ -> null }) { _, _ ->
            flowOf(ProductEffect.Loaded(product = products.getProduct(params.id)))
        }
        on<ProductAction.Increase>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            flowOf(ProductEffect.Increased)
        }
        on<ProductAction.Decrease>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            flowOf(ProductEffect.Decreased)
        }
        on<ProductAction.Order>(Strategy.Sequential, errorFunction = { _ -> null }) { _, state ->
            createOrderEffects(state.quantity)
        }
        on<ProductAction.Close>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            flowOf(ProductEffect.Closed)
        }
    }

    private fun createOrderEffects(quantity: Int): Flow<ProductEffect> {
        val product = products.getProduct(params.id)
        orders.addOrder(OrderModel(productName = product.name, quantity = quantity))
        return flowOf(ProductEffect.Ordered)
    }
}
