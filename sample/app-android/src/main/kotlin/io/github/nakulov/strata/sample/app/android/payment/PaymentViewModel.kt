package io.github.nakulov.strata.sample.app.android.payment

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

class PaymentViewModel(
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
