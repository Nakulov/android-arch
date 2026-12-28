package io.github.nakulov.strata.sample.dagger.app.desktop.window

import dagger.Binds
import dagger.Module
import io.github.nakulov.strata.sample.dagger.payment.api.PaymentOpener

@Module
internal interface WindowPaymentModule {

    @Binds
    fun bindPaymentOpener(opener: WindowPaymentOpener): PaymentOpener
}
