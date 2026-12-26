package io.github.nakulov.strata.sample.dagger.checkout

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createContainerEntry
import io.github.nakulov.strata.sample.dagger.checkout.main.feature.checkout.model.CheckoutParams
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutRoute
import io.github.nakulov.strata.sample.dagger.checkout.main.router.CheckoutStacks
import io.github.nakulov.strata.sample.dagger.checkout.main.view.CheckoutView
import io.github.nakulov.strata.sample.dagger.checkout.main.viewmodel.CheckoutViewModel

@ScreenEntry
internal val checkoutEntry =
    createContainerEntry<CheckoutRoute, CheckoutStacks, CheckoutParams, CheckoutView, CheckoutViewModel>(
        paramsFunction = { route -> CheckoutParams(productId = route.productId, quantity = route.quantity) },
    )
