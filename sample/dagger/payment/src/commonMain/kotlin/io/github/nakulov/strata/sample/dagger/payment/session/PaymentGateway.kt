package io.github.nakulov.strata.sample.dagger.payment.session

// Платёжный сервис. Оплатить можно только в открытом сеансе.
internal interface PaymentGateway {

    // Открывает сеанс и возвращает его номер.
    fun openSession(): Long

    fun pay(sessionId: Long, orderId: Long)

    fun closeSession(sessionId: Long)
}
