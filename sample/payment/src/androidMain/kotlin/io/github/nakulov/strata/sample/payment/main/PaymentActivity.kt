package io.github.nakulov.strata.sample.payment.main

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.host.StrataNavHost
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.sample.payment.confirm.router.ConfirmRoute
import io.github.nakulov.strata.sample.payment.main.feature.payment.PaymentFeature
import io.github.nakulov.strata.sample.payment.main.router.PaymentIntentFormat
import io.github.nakulov.strata.sample.payment.main.router.PaymentRouter
import io.github.nakulov.strata.sample.payment.main.view.PaymentActions
import io.github.nakulov.strata.sample.payment.main.view.PaymentView
import io.github.nakulov.strata.sample.payment.main.view.model.PaymentViewState
import io.github.nakulov.strata.sample.payment.main.viewmodel.PaymentViewModel
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.host.StrataActivity
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StackSlot
import io.github.nakulov.strata.screen.view.StrataView

// Вторая Activity со своим стеком: открывается контрактом PaymentContract, закрывается с результатом через Router.
internal class PaymentActivity :
    StrataActivity<PaymentViewState, NoEvents, PaymentActions, PaymentRouter, PaymentViewModel>(
        viewModelClass = PaymentViewModel::class,
    ) {

    override val screens: Screens = Screens(createPaymentScreens())
    override val startRoute: Route = ConfirmRoute

    override fun createViewModel(): PaymentViewModel {
        return PaymentViewModel(PaymentFeature(orderId = PaymentIntentFormat.getOrderId(intent)))
    }

    override fun createRouter(
        holder: NavigationHolder,
        closer: ActivityCloser,
        logger: StrataScreenLogger,
    ): PaymentRouter {
        return PaymentRouter(closer, logger)
    }

    override fun createView(holder: NavigationHolder): StrataView<PaymentViewState, NoEvents, PaymentActions> {
        return PaymentView(StackSlot { modifier -> StrataNavHost(holder, modifier) })
    }
}
