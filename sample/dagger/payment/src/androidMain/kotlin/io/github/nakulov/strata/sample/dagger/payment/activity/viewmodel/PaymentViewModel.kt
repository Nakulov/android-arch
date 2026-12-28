package io.github.nakulov.strata.sample.dagger.payment.activity.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.PaymentFeature
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.model.PaymentAction
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.model.PaymentParams
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentRouter
import io.github.nakulov.strata.sample.dagger.payment.activity.view.PaymentActions
import io.github.nakulov.strata.sample.dagger.payment.activity.view.model.PaymentViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class PaymentViewModel
@Inject constructor(
    private val feature: PaymentFeature,
    params: PaymentParams,
) : StrataViewModel<PaymentViewState, NoEvents, PaymentActions, PaymentRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    PaymentActions {

    override val viewState: StateFlow<PaymentViewState> = viewStateOf(feature) { _ ->
        PaymentViewState(orderId = params.orderId)
    }

    override val actions: PaymentActions
        get() = this

    override fun close() {
        feature.accept(PaymentAction.Close)
    }
}
