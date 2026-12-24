package io.github.nakulov.strata.sample.dagger.catalog

import dagger.BindsInstance
import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage

// Маленький граф экранов модуля: вместо зависимостей приложения — то, что передаст тест.
@Component(modules = [CatalogEntryModule::class, ProductEntryModule::class])
internal interface CatalogTestComponent {

    fun screens(): Set<ScreenFactory<*>>

    @Component.Factory
    interface Factory {

        fun create(
            @BindsInstance
            products: ProductStorage,
            @BindsInstance
            orders: OrderStorage,
            @BindsInstance
            contract: OrdersContract,
        ): CatalogTestComponent
    }
}
