package io.github.nakulov.strata.sample.dagger.checkout

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createContainerEntry
import io.github.nakulov.strata.dagger.entry.createNestedScreenEntry
import io.github.nakulov.strata.sample.dagger.checkout.delivery.view.DeliveryView
import io.github.nakulov.strata.sample.dagger.checkout.delivery.viewmodel.DeliveryParams
import io.github.nakulov.strata.sample.dagger.checkout.delivery.viewmodel.DeliveryViewModel
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutParams
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutRoute
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutStacks
import io.github.nakulov.strata.sample.dagger.checkout.main.router.DeliveryRoute
import io.github.nakulov.strata.sample.dagger.checkout.main.view.CheckoutView
import io.github.nakulov.strata.sample.dagger.checkout.main.viewmodel.CheckoutViewModel

@ScreenEntry
internal val checkoutEntry =
    createContainerEntry<CheckoutRoute, CheckoutStacks, CheckoutParams, CheckoutView, CheckoutViewModel>(
        paramsFunction = { route -> CheckoutParams(productId = route.productId, quantity = route.quantity) },
    )

@ScreenEntry
internal val deliveryEntry =
    createNestedScreenEntry<DeliveryRoute, CheckoutViewModel, DeliveryParams, DeliveryView, DeliveryViewModel>(
        paramsFunction = { _, checkout -> DeliveryParams(checkout = checkout.handle) },
    )
