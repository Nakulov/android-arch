package io.github.nakulov.strata.sample.app.android.payment

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.navigation.screen.screen
import io.github.nakulov.strata.sample.app.android.navigation.DemoScreen
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.host.StrataActivity
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

private const val CONFIRM_TITLE = "Подтвердите оплату на панели сверху"

// Вторая Activity со своим стеком: открывается контрактом PaymentContract, закрывается с результатом через Router.
class PaymentActivity : StrataActivity<PaymentViewState, NoEvents, PaymentActions, PaymentRouter, PaymentViewModel>(
    viewModelClass = PaymentViewModel::class,
) {

    override val screens: Screens = Screens(
        setOf(screen<PaymentRoute> { _ -> DemoScreen(title = CONFIRM_TITLE, actions = emptyMap()) }),
    )
    override val startRoute: Route = PaymentRoute

    override fun createViewModel(): PaymentViewModel {
        return PaymentViewModel(PaymentFeature(orderId = PaymentContract.getOrderId(intent)))
    }

    override fun createRouter(
        holder: NavigationHolder,
        closer: ActivityCloser,
        logger: StrataScreenLogger,
    ): PaymentRouter {
        return PaymentRouter(closer, logger)
    }

    override fun createView(holder: NavigationHolder): StrataView<PaymentViewState, NoEvents, PaymentActions> {
        return PaymentView(holder)
    }
}
