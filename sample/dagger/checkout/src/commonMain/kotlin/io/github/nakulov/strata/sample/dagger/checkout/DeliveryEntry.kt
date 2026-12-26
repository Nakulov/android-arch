package io.github.nakulov.strata.sample.dagger.checkout

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createNestedScreenEntry
import io.github.nakulov.strata.sample.dagger.checkout.delivery.view.DeliveryView
import io.github.nakulov.strata.sample.dagger.checkout.delivery.viewmodel.DeliveryParams
import io.github.nakulov.strata.sample.dagger.checkout.delivery.viewmodel.DeliveryViewModel
import io.github.nakulov.strata.sample.dagger.checkout.main.router.DeliveryRoute
import io.github.nakulov.strata.sample.dagger.checkout.main.viewmodel.CheckoutViewModel

@ScreenEntry
internal val deliveryEntry =
    createNestedScreenEntry<DeliveryRoute, CheckoutViewModel, DeliveryParams, DeliveryView, DeliveryViewModel>(
        paramsFunction = { _, checkout -> DeliveryParams(checkout = checkout.handle) },
    )
