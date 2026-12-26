package io.github.nakulov.strata.sample.dagger.checkout.delivery.view

import io.github.nakulov.strata.sample.dagger.order.storage.api.model.DeliveryModel
import io.github.nakulov.strata.screen.view.ViewActions

internal interface DeliveryActions : ViewActions {

    fun select(delivery: DeliveryModel)

    fun goNext()

    fun close()
}
