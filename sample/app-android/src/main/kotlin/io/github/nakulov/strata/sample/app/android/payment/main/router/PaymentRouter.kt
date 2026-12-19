package io.github.nakulov.strata.sample.app.android.payment.main.router

import io.github.nakulov.strata.sample.app.android.payment.main.view.PaymentActions
import io.github.nakulov.strata.screen.host.ActivityCloser
import io.github.nakulov.strata.screen.log.StrataScreenLogger
import io.github.nakulov.strata.screen.news.Router

// Закрытие с результатом — через ActivityCloser: closer приходит заново с Router в каждом onCreate.
internal class PaymentRouter(
    private val closer: ActivityCloser,
    logger: StrataScreenLogger,
) : Router<PaymentNavigation, PaymentActions>(
    navigationClass = PaymentNavigation::class,
    logger = logger,
) {

    override fun onNavigation(news: PaymentNavigation) {
        when (news) {
            is PaymentNavigation.Paid -> closer.close(PaymentIntentFormat.createPaidIntent(news.orderId))
            is PaymentNavigation.Cancelled -> closer.close()
        }
    }
}
