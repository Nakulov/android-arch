package io.github.nakulov.strata.sample.dagger.orders

import dagger.BindsInstance
import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage

// Маленький граф одного экрана: вместо хранилища приложения — то, что передаст тест.
@Component(modules = [OrdersEntryModule::class])
internal interface OrdersTestComponent {

    fun screens(): Set<ScreenFactory<*>>

    @Component.Factory
    interface Factory {

        fun create(
            @BindsInstance
            storage: OrderStorage,
        ): OrdersTestComponent
    }
}
