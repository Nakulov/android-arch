package io.github.nakulov.strata.sample.dagger.checkout

import dagger.BindsInstance
import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage

// Маленький граф экранов модуля: вместо хранилищ приложения — то, что передаст тест.
@Component(
    modules = [
        CheckoutEntryModule::class,
        DeliveryEntryModule::class,
        ReviewEntryModule::class,
    ],
)
internal interface CheckoutTestComponent {

    fun screens(): Set<ScreenFactory<*>>

    @Component.Factory
    interface Factory {

        fun create(
            @BindsInstance
            products: ProductStorage,
            @BindsInstance
            orders: OrderStorage,
        ): CheckoutTestComponent
    }
}
