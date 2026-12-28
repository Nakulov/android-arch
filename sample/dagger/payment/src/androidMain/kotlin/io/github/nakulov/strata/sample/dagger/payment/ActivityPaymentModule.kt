package io.github.nakulov.strata.sample.dagger.payment

import dagger.Module
import dagger.Provides
import io.github.nakulov.strata.sample.dagger.payment.api.PaymentOpener
import io.github.nakulov.strata.sample.dagger.payment.shell.router.ActivityPaymentOpener

/** Открывает оплату в отдельной Activity. Модуль подключает приложение: на desktop оплата открывается иначе. */
@Module
object ActivityPaymentModule {

    @Provides
    fun providePaymentOpener(): PaymentOpener {
        return ActivityPaymentOpener()
    }
}
