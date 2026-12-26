package io.github.nakulov.strata.sample.dagger.checkout

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createNestedScreenEntry
import io.github.nakulov.strata.sample.dagger.checkout.main.router.ReviewRoute
import io.github.nakulov.strata.sample.dagger.checkout.main.viewmodel.CheckoutViewModel
import io.github.nakulov.strata.sample.dagger.checkout.review.view.ReviewView
import io.github.nakulov.strata.sample.dagger.checkout.review.viewmodel.ReviewParams
import io.github.nakulov.strata.sample.dagger.checkout.review.viewmodel.ReviewViewModel

@ScreenEntry
internal val reviewEntry =
    createNestedScreenEntry<ReviewRoute, CheckoutViewModel, ReviewParams, ReviewView, ReviewViewModel>(
        paramsFunction = { _, checkout -> ReviewParams(checkout = checkout.handle) },
    )
