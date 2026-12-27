package io.github.nakulov.strata.sample.dagger.payment

import io.github.nakulov.strata.dagger.entry.ScreenEntry
import io.github.nakulov.strata.dagger.entry.createScreenEntry
import io.github.nakulov.strata.sample.dagger.payment.main.router.UnpaidRoute
import io.github.nakulov.strata.sample.dagger.payment.main.view.UnpaidView
import io.github.nakulov.strata.sample.dagger.payment.main.viewmodel.UnpaidViewModel

@ScreenEntry(stack = PaymentStack::class)
internal val unpaidEntry = createScreenEntry<UnpaidRoute, UnpaidView, UnpaidViewModel>()
