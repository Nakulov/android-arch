package io.github.nakulov.strata.sample.app.android.payment.main.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.sample.app.android.payment.main.feature.payment.PaymentFeature
import io.github.nakulov.strata.sample.app.android.payment.main.feature.payment.model.PaymentAction
import io.github.nakulov.strata.sample.app.android.payment.main.router.PaymentRouter
import io.github.nakulov.strata.sample.app.android.payment.main.view.PaymentActions
import io.github.nakulov.strata.sample.app.android.payment.main.view.model.PaymentViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

internal class PaymentViewModel(
    private val feature: PaymentFeature,
) : StrataViewModel<PaymentViewState, NoEvents, PaymentActions, PaymentRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    PaymentActions {

    override val viewState: StateFlow<PaymentViewState> = viewStateOf(feature) { orderId ->
        PaymentViewState(orderId = orderId)
    }

    override val actions: PaymentActions
        get() = this

    override fun pay() {
        feature.accept(PaymentAction.Pay)
    }

    override fun cancel() {
        feature.accept(PaymentAction.Cancel)
    }
}
