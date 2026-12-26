package io.github.nakulov.strata.sample.dagger.order.storage

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first

class MemoryOrderStorageSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val storage = MemoryOrderStorage()

    shouldReturnTest(expected = emptyList(), options = TestOptions(name = "заказов ещё нет")) {
        storage.observeOrders()
            .first()
    }

    given(name = "два одинаковых заказа и ещё один") {
        // Поток взят до заказов: открытая история получает их без нового запроса.
        val orders = storage.observeOrders()
        `when` {
            storage.addOrder(makeKettleOrder())
            storage.addOrder(makeKettleOrder())
            storage.addOrder(makeMugOrder())
            then {
                orders.first() shouldBe makeThreeOrders()
            }
        }
    }
})
