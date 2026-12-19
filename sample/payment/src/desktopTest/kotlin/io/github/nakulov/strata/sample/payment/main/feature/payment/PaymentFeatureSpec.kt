package io.github.nakulov.strata.sample.payment.main.feature.payment

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.core.test.test
import io.github.nakulov.strata.sample.payment.main.feature.payment.model.PaymentAction
import io.github.nakulov.strata.sample.payment.main.router.PaymentNavigation
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verifySequence
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentFeatureSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val newsConsumer = mockk<(List<PaymentNavigation>) -> Unit> {
        justRun { this@mockk(any()) }
    }
    val feature = PaymentFeature(orderId = 7L)

    withGivens(
        nameFn = { case -> "действие: ${case.arg1}" },
        case(arg1 = PaymentAction.Pay, arg2 = PaymentNavigation.Paid(orderId = 7L)),
        case(arg1 = PaymentAction.Cancel, arg2 = PaymentNavigation.Cancelled),
    ) { action, expected ->
        `when` {
            runTest {
                feature.test(this) { news ->
                    accept(action)
                    advanceUntilIdle()
                    newsConsumer(news)
                }
            }
            then {
                verifySequence { newsConsumer(listOf(expected)) }
            }
        }
    }
})
