package io.github.nakulov.strata.sample.app.android.session

import io.github.nakulov.strata.navigation.Route
import io.github.nakulov.strata.navigation.holder.NavigationHolder
import io.github.nakulov.strata.navigation.screen.Screens
import io.github.nakulov.strata.sample.app.android.navigation.DemoRoute
import io.github.nakulov.strata.sample.app.android.navigation.createDemoScreens
import io.github.nakulov.strata.sample.app.android.payment.PaymentContract
import io.github.nakulov.strata.sample.app.android.session.feature.session.SessionFeature
import io.github.nakulov.strata.sample.app.android.session.router.SessionRouter
import io.github.nakulov.strata.sample.app.android.session.view.SessionActions
import io.github.nakulov.strata.sample.app.android.session.view.SessionView
import io.github.nakulov.strata.sample.app.android.session.view.model.SessionViewState
import io.github.nakulov.strata.sample.app.android.session.viewmodel.SessionViewModel
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.host.StrataActivity
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.StrataView

// Каталог примеров — задача #11; пока Activity показывает демо навигации под панелью сессии.
class MainActivity : StrataActivity<SessionViewState, NoEvents, SessionActions, SessionRouter, SessionViewModel>(
    viewModelClass = SessionViewModel::class,
) {

    override val screens: Screens = createDemoScreens()
    override val startRoute: Route = DemoRoute.Login

    // Лаунчер регистрируется до STARTED — полем; результат после убийства процесса приходит после onCreate, когда
    // actions уже доступны.
    private val paymentLauncher = registerForActivityResult(PaymentContract()) { paidOrderId ->
        actions.applyPayment(paidOrderId)
    }

    override fun createViewModel(): SessionViewModel {
        return SessionViewModel(SessionFeature())
    }

    override fun createRouter(
        holder: NavigationHolder,
        closer: ActivityCloser,
        logger: StrataScreenLogger,
    ): SessionRouter {
        return SessionRouter(
            holder,
            paymentLauncher = { orderId -> paymentLauncher.launch(orderId) },
            logger,
        )
    }

    override fun createView(holder: NavigationHolder): StrataView<SessionViewState, NoEvents, SessionActions> {
        return SessionView(holder)
    }
}
