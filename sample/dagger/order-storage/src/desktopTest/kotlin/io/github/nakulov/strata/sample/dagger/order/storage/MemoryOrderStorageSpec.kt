package io.github.nakulov.strata.sample.dagger.order.storage

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.then
import io.github.nakulov.kotestkit.`when`
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.OrderModel
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class MemoryOrderStorageSpec : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerRoot

    val storage = MemoryOrderStorage()

    shouldReturnTest(expected = emptyList(), options = TestOptions(name = "заказов ещё нет")) {
        storage.observeOrders()
            .first()
    }

    given(name = "два одинаковых заказа и ещё один") {
        val received = mutableListOf<List<OrderModel>>()
        `when` {
            runTest {
                // Подписка — до заказов: открытая история получает их без нового запроса.
                backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                    storage.observeOrders()
                        .toList(received)
                }
                storage.addOrder(makeNewKettle())
                storage.addOrder(makeNewKettle())
                storage.addOrder(makeNewMug())
            }
            then {
                received shouldBe makeReceivedOrders()
            }
        }
    }

    withGivens(
        nameFn = { case -> "оплата, когда есть два одинаковых заказа: ${case.arg1}" },
        case(
            arg1 = "оплачен второй",
            arg2 = 2L,
            arg3 = makeSecondPaid(),
        ),
        case(
            arg1 = "заказа с таким номером нет — ничего не меняется",
            arg2 = 3L,
            arg3 = makeNonePaid(),
        ),
    ) { _, orderId, expected ->
        storage.addOrder(makeNewKettle())
        storage.addOrder(makeNewKettle())
        `when` {
            storage.markPaid(orderId)
            val orders = storage.observeOrders()
                .first()
            then {
                orders shouldBe expected
            }
        }
    }
})
