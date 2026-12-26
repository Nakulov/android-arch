package io.github.nakulov.strata.sample.dagger.checkout.review.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutAction
import io.github.nakulov.strata.sample.dagger.checkout.review.view.ReviewActions
import io.github.nakulov.strata.sample.dagger.checkout.review.view.model.ReviewViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

// Своей фичи у шага нет: заказ и переходы — у общей фичи оформления.
internal class ReviewViewModel
@Inject constructor(
    params: ReviewParams,
) : StrataViewModel<ReviewViewState, NoEvents, ReviewActions, NoNavigationRouter>(
    features = emptyList(),
    sharedFeatures = listOf(params.checkout),
    eventClass = NoEvents::class,
),
    ReviewActions {

    override val viewState: StateFlow<ReviewViewState> = viewStateOf(params.checkout) { state ->
        ReviewViewState(delivery = state.delivery)
    }

    override val actions: ReviewActions
        get() = this

    private val checkout = params.checkout

    override fun goBack() {
        checkout.accept(CheckoutAction.ReturnToDelivery)
    }

    override fun order() {
        checkout.accept(CheckoutAction.Order)
    }
}
