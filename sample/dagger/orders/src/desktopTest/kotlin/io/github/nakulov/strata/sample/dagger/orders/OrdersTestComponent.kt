package io.github.nakulov.strata.sample.dagger.orders

import dagger.BindsInstance
import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.payment.api.PaymentOpener

// Маленький граф одного экрана: вместо хранилища и открытия оплаты из приложения — то, что передаст тест.
@Component(modules = [OrdersEntryModule::class])
internal interface OrdersTestComponent {

    fun screens(): Set<ScreenFactory<*>>

    @Component.Factory
    interface Factory {

        fun create(
            @BindsInstance
            storage: OrderStorage,
            @BindsInstance
            paymentOpener: PaymentOpener,
        ): OrdersTestComponent
    }
}
