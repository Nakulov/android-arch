package io.github.nakulov.strata.sample.dagger.payment.session

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec

private const val ORDER_ID = 5L

class DemoPaymentGatewaySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val gateway = DemoPaymentGateway()
    val firstId = gateway.createSession()
    val secondId = gateway.createSession()

    shouldReturnTest(expected = listOf(1L, 2L), options = TestOptions(name = "у сеансов разные номера")) {
        listOf(firstId, secondId)
    }

    shouldReturnTest(expected = Unit, options = TestOptions(name = "первый сеанс закрыт, второй открыт")) {
        gateway.closeSession(firstId)
        gateway.pay(secondId, ORDER_ID)
    }

    shouldThrowWithMessageTest<IllegalStateException>(message = "Сеанс 1 закрыт: заказ 5 не оплачен") {
        gateway.closeSession(firstId)
        gateway.pay(firstId, ORDER_ID)
    }
})
