package io.github.nakulov.strata.sample.dagger.app.android

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.sample.dagger.order.storage.OrderStorageModule
import io.github.nakulov.strata.sample.dagger.products.ProductsModule
import javax.inject.Singleton

@StrataApp
@Singleton
@Component(
    modules = [
        StrataAppModule::class,
        OrderStorageModule::class,
        OrdersContractModule::class,
        ProductsModule::class,
    ],
)
internal interface AppComponent {

    fun getMainStack(): StackFactory<MainStack>
}
