package io.github.nakulov.strata.sample.dagger.payment.activity.router

import io.github.nakulov.strata.sample.dagger.payment.activity.view.PaymentActions
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router
import javax.inject.Inject

// Закрывает саму Activity, а не экран её стека. closer новый в каждом onCreate, как и Router.
internal class PaymentRouter
@Inject constructor(
    private val closer: ActivityCloser,
    logger: StrataScreenLogger,
) : Router<PaymentNavigation, PaymentActions>(navigationClass = PaymentNavigation::class, logger) {

    override fun onNavigation(news: PaymentNavigation) {
        when (news) {
            is PaymentNavigation.Closed -> closer.close()
        }
    }
}
