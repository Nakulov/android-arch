package io.github.nakulov.strata.sample.dagger.payment.session

import io.github.nakulov.strata.dagger.stack.StackLifecycle
import io.github.nakulov.strata.dagger.stack.StackScope
import javax.inject.Inject

// Общий объект стека: один на все экраны кассы. Сеанс закрывается вместе с окном, уже после экранов.
@StackScope
internal class PaymentSession
@Inject constructor(
    private val gateway: PaymentGateway,
    lifecycle: StackLifecycle,
) {

    val id: Long = gateway.createSession()

    init {
        lifecycle.onClose { gateway.closeSession(id) }
    }

    fun pay(orderId: Long) {
        gateway.pay(sessionId = id, orderId)
    }
}
