package io.github.nakulov.strata.sample.dagger.payment

import dagger.BindsInstance
import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.payment.session.PaymentSession

// Маленький граф экранов кассы: вместо хранилища приложения и сеанса стека — то, что передаст тест.
@Component(modules = [UnpaidEntryModule::class, ConfirmEntryModule::class])
internal interface PaymentTestComponent {

    fun screens(): Set<ScreenFactory<*>>

    @Component.Factory
    interface Factory {

        fun create(
            @BindsInstance
            storage: OrderStorage,
            @BindsInstance
            session: PaymentSession,
        ): PaymentTestComponent
    }
}
