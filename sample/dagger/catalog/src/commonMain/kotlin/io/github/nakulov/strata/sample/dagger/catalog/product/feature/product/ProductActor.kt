package io.github.nakulov.strata.sample.dagger.catalog.product.feature.product

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductAction
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductEffect
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductParams
import io.github.nakulov.strata.sample.dagger.catalog.product.feature.product.model.ProductState
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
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
            addOrder(state.quantity)
            flowOf(ProductEffect.Ordered)
        }
        on<ProductAction.Close>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            flowOf(ProductEffect.Closed)
        }
    }

    private fun addOrder(quantity: Int) {
        val product = products.getProduct(params.id)
        // Выбора доставки на карточке нет: заказ с неё забирают сами.
        orders.addOrder(
            OrderModel(
                productName = product.name,
                quantity = quantity,
                delivery = DeliveryModel.PICKUP,
            ),
        )
    }
}
