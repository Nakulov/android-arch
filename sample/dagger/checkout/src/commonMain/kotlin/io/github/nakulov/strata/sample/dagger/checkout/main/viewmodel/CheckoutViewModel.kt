package io.github.nakulov.strata.sample.dagger.checkout.main.viewmodel

import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.CheckoutFeature
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutAction
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutState
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutRouter
import io.github.nakulov.strata.sample.dagger.checkout.main.view.model.CheckoutViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

// Держит общую фичу шагов: пока оформление открыто, она одна на все шаги.
internal class CheckoutViewModel
@Inject constructor(
    private val feature: CheckoutFeature,
) : StrataViewModel<CheckoutViewState, NoEvents, NoActions, CheckoutRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<CheckoutViewState> = viewStateOf(feature) { state ->
        CheckoutViewState(
            quantity = state.quantity,
            productName = state.product
                ?.name,
        )
    }

    // Своих действий у контейнера нет: шаги работают с фичей через handle.
    override val actions: NoActions = NoActions

    val handle: FeatureHandle<CheckoutAction, CheckoutState>
        get() = feature

    override fun onCreate() {
        feature.accept(CheckoutAction.Load)
    }
}
