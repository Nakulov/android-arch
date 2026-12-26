package io.github.nakulov.strata.sample.dagger.checkout.delivery.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.checkout.delivery.view.DeliveryActions
import io.github.nakulov.strata.sample.dagger.checkout.delivery.view.model.DeliveryViewState
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutAction
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

// Своей фичи у шага нет: выбор и переходы — у общей фичи оформления.
internal class DeliveryViewModel
@Inject constructor(
    params: DeliveryParams,
) : StrataViewModel<DeliveryViewState, NoEvents, DeliveryActions, NoNavigationRouter>(
    features = emptyList(),
    sharedFeatures = listOf(params.checkout),
    eventClass = NoEvents::class,
),
    DeliveryActions {

    override val viewState: StateFlow<DeliveryViewState> = viewStateOf(params.checkout) { state ->
        DeliveryViewState(selected = state.delivery)
    }

    override val actions: DeliveryActions
        get() = this

    private val checkout = params.checkout

    override fun select(delivery: DeliveryModel) {
        checkout.accept(CheckoutAction.SelectDelivery(delivery = delivery))
    }

    override fun goNext() {
        checkout.accept(CheckoutAction.OpenReview)
    }

    override fun close() {
        checkout.accept(CheckoutAction.Close)
    }
}
