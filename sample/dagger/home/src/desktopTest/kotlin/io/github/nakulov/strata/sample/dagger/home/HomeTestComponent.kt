package io.github.nakulov.strata.sample.dagger.home

import dagger.BindsInstance
import dagger.Component
import io.github.nakulov.strata.navigation.screen.ScreenFactory
import io.github.nakulov.strata.sample.dagger.catalog.api.CatalogContract
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract

// Маленький граф одного контейнера: вместо разделов приложения — контракты, которые передаст тест.
@Component(modules = [HomeEntryModule::class])
internal interface HomeTestComponent {

    fun screens(): Set<ScreenFactory<*>>

    @Component.Factory
    interface Factory {

        fun create(
            @BindsInstance
            catalog: CatalogContract,
            @BindsInstance
            orders: OrdersContract,
        ): HomeTestComponent
    }
}
