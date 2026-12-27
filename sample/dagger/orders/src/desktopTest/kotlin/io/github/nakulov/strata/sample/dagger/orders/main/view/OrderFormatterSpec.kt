package io.github.nakulov.strata.sample.dagger.orders.main.view

import io.github.nakulov.kotestkit.case
import io.github.nakulov.kotestkit.shouldReturnTest
import io.github.nakulov.kotestkit.withGivens
import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.kotest.core.spec.style.BehaviorSpec

class OrderFormatterSpec : BehaviorSpec({
    val formatter = OrderFormatter(separator = " — ")

    withGivens(
        nameFn = { case -> "доставка: ${case.arg1}, оплачен: ${case.arg2}" },
        case(
            arg1 = DeliveryModel.PICKUP,
            arg2 = false,
            arg3 = "Чайник — 2, самовывоз",
        ),
        case(
            arg1 = DeliveryModel.COURIER,
            arg2 = false,
            arg3 = "Чайник — 2, курьер",
        ),
        case(
            arg1 = DeliveryModel.COURIER,
            arg2 = true,
            arg3 = "Чайник — 2, курьер, оплачен",
        ),
    ) { delivery, isPaid, expected ->
        shouldReturnTest(expected) { formatter.createLine(makeKettleOrder(delivery, isPaid)) }
    }
})
