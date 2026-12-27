package io.github.nakulov.strata.sample.dagger.payment.session

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class DemoPaymentGatewaySpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val gateway = DemoPaymentGateway()
    val firstId = gateway.openSession()
    val secondId = gateway.openSession()

    shouldReturnTest(expected = listOf(1L, 2L), options = TestOptions(name = "у сеансов разные номера")) {
        listOf(firstId, secondId)
    }

    given(name = "первый сеанс закрыт, второй открыт") {
        `when` {
            gateway.closeSession(firstId)
            val payment = gateway.pay(secondId, orderId = 5)
            then {
                payment shouldBe Unit
            }
        }
    }

    shouldThrowWithMessageTest<IllegalStateException>(message = "Сеанс 1 закрыт: заказ 5 не оплачен") {
        gateway.closeSession(firstId)
        gateway.pay(firstId, orderId = 5)
    }
})
