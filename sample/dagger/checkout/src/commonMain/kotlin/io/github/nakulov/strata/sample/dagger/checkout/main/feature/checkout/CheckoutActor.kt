package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutAction
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutEffect
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutParams
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutState
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.NewOrderModel
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

internal class CheckoutActor
@Inject constructor(
    private val params: CheckoutParams,
    private val products: ProductStorage,
    private val orders: OrderStorage,
) : Actor<CheckoutAction, CheckoutState, CheckoutEffect>() {

    init {
        // Данные в памяти: ошибка здесь — ошибка в коде, приложение падает.
        on<CheckoutAction.Load>(Strategy.Latest, errorFunction = { _ -> null }) { _, _ ->
            flowOf(CheckoutEffect.Loaded(product = products.getProduct(params.productId)))
        }
        on<CheckoutAction.SelectDelivery>(Strategy.Sequential, errorFunction = { _ -> null }) { select, _ ->
            flowOf(CheckoutEffect.DeliverySelected(delivery = select.delivery))
        }
        on<CheckoutAction.OpenReview>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            flowOf(CheckoutEffect.ReviewOpened)
        }
        on<CheckoutAction.ReturnToDelivery>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            flowOf(CheckoutEffect.DeliveryReturned)
        }
        // Состояние здесь — на момент приёма действия, второе нажатие по нему не отличить: повтор отсекает фича.
        on<CheckoutAction.Order>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            flowOf(CheckoutEffect.OrderRequested)
        }
        on<CheckoutAction.SaveOrder>(Strategy.Sequential, errorFunction = { _ -> null }) { _, state ->
            addOrder(state)
            flowOf(CheckoutEffect.Ordered)
        }
        on<CheckoutAction.Close>(Strategy.Sequential, errorFunction = { _ -> null }) { _, _ ->
            flowOf(CheckoutEffect.Closed)
        }
    }

    private fun addOrder(state: CheckoutState) {
        val product = products.getProduct(params.productId)
        orders.addOrder(
            NewOrderModel(
                productName = product.name,
                quantity = state.quantity,
                delivery = state.delivery,
            ),
        )
    }
}
