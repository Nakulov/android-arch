package io.github.nakulov.strata.sample.dagger.payment.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import javax.inject.Inject
import javax.inject.Singleton

// Ненастоящий сервис: денег не списывает, только помнит открытые сеансы. Как и настоящий, он один на всё приложение,
// поэтому у двух касс разные номера сеансов.
@Singleton
internal class DemoPaymentGateway
@Inject constructor() : PaymentGateway {

    private val lastSessionId = MutableStateFlow(value = 0L)
    private val openSessionIds = MutableStateFlow<Set<Long>>(emptySet())

    override fun createSession(): Long {
        val sessionId = lastSessionId.updateAndGet { last -> last + 1 }
        openSessionIds.update { opened -> opened + sessionId }
        return sessionId
    }

    override fun pay(sessionId: Long, orderId: Long) {
        check(sessionId in openSessionIds.value) { "Сеанс $sessionId закрыт: заказ $orderId не оплачен" }
    }

    override fun closeSession(sessionId: Long) {
        openSessionIds.update { opened -> opened - sessionId }
    }
}
