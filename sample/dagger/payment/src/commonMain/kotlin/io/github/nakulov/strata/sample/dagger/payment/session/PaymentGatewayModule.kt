package io.github.nakulov.strata.sample.dagger.payment.session

import dagger.Binds
import dagger.Module

// Подключён к стеку кассы через @StackModules: остальные стеки приложения платёжного сервиса не видят.
@Module
internal interface PaymentGatewayModule {

    @Binds
    fun bindPaymentGateway(gateway: DemoPaymentGateway): PaymentGateway
}
