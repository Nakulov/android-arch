package io.github.nakulov.strata.sample.dagger.order.storage

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class MemoryOrderStorageSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val storage = MemoryOrderStorage()

    shouldReturnTest(expected = emptyList(), options = TestOptions(name = "заказов ещё нет")) {
        storage.getOrders()
    }

    given(name = "два одинаковых заказа и ещё один") {
        `when` {
            storage.addOrder(makeKettleOrder())
            storage.addOrder(makeKettleOrder())
            storage.addOrder(makeMugOrder())
            then {
                storage.getOrders() shouldBe makeThreeOrders()
            }
        }
    }
})
