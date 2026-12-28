package io.github.nakulov.strata.sample.dagger.payment

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.sample.dagger.payment.confirm.feature.confirm.model.ConfirmParams
import io.github.nakulov.strata.sample.dagger.payment.confirm.router.ConfirmRoute
import io.github.nakulov.strata.sample.dagger.payment.confirm.view.ConfirmView
import io.github.nakulov.strata.sample.dagger.payment.confirm.viewmodel.ConfirmViewModel

@ScreenEntry(stack = PaymentStack::class)
internal val confirmEntry = createScreenEntry<ConfirmRoute, ConfirmParams, ConfirmView, ConfirmViewModel>(
    paramsFunction = { route ->
        ConfirmParams(orderId = route.orderId, isOpenedFromList = route.isOpenedFromList)
    },
)
