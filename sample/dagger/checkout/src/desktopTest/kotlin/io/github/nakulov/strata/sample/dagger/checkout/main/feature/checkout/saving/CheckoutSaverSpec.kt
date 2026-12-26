package io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.saving

import io.github.nakulov.kotestkit.TestOptions
import io.github.nakulov.kotestkit.serialization.withJson
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutState
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.kotest.core.spec.style.BehaviorSpec

class CheckoutSaverSpec : BehaviorSpec({
    val saver = CheckoutSaver()
    val courier = CheckoutSaved(delivery = DeliveryModel.COURIER)
    val pickup = CheckoutSaved(delivery = DeliveryModel.PICKUP)

    shouldReturnTest(expected = courier, options = TestOptions(name = "save отдаёт только способ доставки")) {
        saver.save(CheckoutState(quantity = 3, delivery = DeliveryModel.COURIER))
    }

    shouldReturnTest(
        expected = CheckoutState(quantity = 3, delivery = DeliveryModel.COURIER),
        options = TestOptions(name = "restore берёт доставку, количество — из начального состояния"),
    ) {
        saver.restore(initial = CheckoutState(quantity = 3), saved = courier)
    }

    // Сохранённое состояние переживает смену версии: смена имени поля или способа доставки потеряла бы выбор.
    withJson {
        shouldDecodeTest(resource = COURIER_SAVED_RESOURCE, expected = courier)
        shouldEncodeTest(value = courier, resource = COURIER_SAVED_RESOURCE)
        shouldDecodeTest(resource = PICKUP_SAVED_RESOURCE, expected = pickup)
        shouldEncodeTest(value = pickup, resource = PICKUP_SAVED_RESOURCE)
    }
})
