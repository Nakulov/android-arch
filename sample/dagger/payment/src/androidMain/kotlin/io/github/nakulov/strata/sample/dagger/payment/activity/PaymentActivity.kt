package io.github.nakulov.strata.sample.dagger.payment.activity

import android.content.Intent
import io.github.nakulov.strata.dagger.activity.ActivityEntry
import io.github.nakulov.strata.dagger.activity.InjectedActivity
import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.sample.dagger.payment.PaymentStack
import io.github.nakulov.strata.sample.dagger.payment.activity.feature.payment.model.PaymentParams
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentIntentFormat
import io.github.nakulov.strata.sample.dagger.payment.activity.router.PaymentRouter
import io.github.nakulov.strata.sample.dagger.payment.activity.view.PaymentActions
import io.github.nakulov.strata.sample.dagger.payment.activity.view.PaymentView
import io.github.nakulov.strata.sample.dagger.payment.activity.view.model.PaymentViewState
import io.github.nakulov.strata.sample.dagger.payment.activity.viewmodel.PaymentViewModel
import io.github.nakulov.strata.sample.dagger.payment.createPaymentStartRoute
import io.github.nakulov.strata.screen.news.NoEvents

// Касса одного заказа. Результат не возвращает: оплаченный заказ отмечен в хранилище, «Заказы» на него подписаны.
@ActivityEntry(stack = PaymentStack::class)
internal class PaymentActivity :
    InjectedActivity<PaymentViewState, NoEvents, PaymentActions, PaymentRouter, PaymentView, PaymentViewModel>(
        viewModelClass = PaymentViewModel::class,
    ) {

    // get(), а не значение: в конструкторе Activity её Intent ещё нет.
    override val startRoute: Route
        get() = createPaymentStartRoute(PaymentIntentFormat.getOrderId(intent))

    override fun createParams(intent: Intent): PaymentParams {
        return PaymentParams(orderId = PaymentIntentFormat.getOrderId(intent))
    }
}
