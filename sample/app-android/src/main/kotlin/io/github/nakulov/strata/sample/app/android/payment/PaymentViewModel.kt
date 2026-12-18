package io.github.nakulov.strata.sample.app.android.payment

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

class PaymentViewModel(
    private val feature: PaymentFeature,
) : StrataViewModel<Long, Nothing, PaymentActions, PaymentRouter>(
    features = listOf(feature),
    eventClass = Nothing::class,
),
    PaymentActions {

    override val viewState: StateFlow<Long> = viewStateOf(feature) { orderId -> orderId }

    override val actions: PaymentActions
        get() = this

    override fun pay() {
        feature.accept(PaymentAction.Pay)
    }

    override fun cancel() {
        feature.accept(PaymentAction.Cancel)
    }
}
