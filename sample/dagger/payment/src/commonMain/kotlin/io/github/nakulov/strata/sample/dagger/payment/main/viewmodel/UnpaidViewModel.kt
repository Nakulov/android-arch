package io.github.nakulov.strata.sample.dagger.payment.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.UnpaidFeature
import io.github.nakulov.strata.sample.dagger.payment.main.feature.unpaid.model.UnpaidAction
import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidRouter
import io.github.nakulov.strata.sample.dagger.payment.main.view.UnpaidActions
import io.github.nakulov.strata.sample.dagger.payment.main.view.model.UnpaidViewState
import io.github.nakulov.strata.sample.dagger.payment.session.PaymentSession
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class UnpaidViewModel
@Inject constructor(
    private val feature: UnpaidFeature,
    session: PaymentSession,
) : StrataViewModel<UnpaidViewState, NoEvents, UnpaidActions, UnpaidRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    UnpaidActions {

    override val viewState: StateFlow<UnpaidViewState> = viewStateOf(feature) { state ->
        UnpaidViewState(sessionId = session.id, orders = state.orders)
    }

    override val actions: UnpaidActions
        get() = this

    override fun onCreate() {
        feature.accept(UnpaidAction.Observe)
    }

    override fun openOrder(orderId: Long) {
        feature.accept(UnpaidAction.OpenOrder(orderId = orderId))
    }
}
