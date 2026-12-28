package io.github.nakulov.strata.sample.dagger.app.android

import dagger.Component
import io.github.nakulov.strata.dagger.activity.ActivityFactories
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.sample.dagger.order.storage.OrderStorageModule
import io.github.nakulov.strata.sample.dagger.payment.ActivityPaymentModule
import io.github.nakulov.strata.sample.dagger.products.ProductsModule
import javax.inject.Singleton

@StrataApp
@Singleton
@Component(
    modules = [
        StrataAppModule::class,
        ActivityPaymentModule::class,
        OrderStorageModule::class,
        ProductsModule::class,
    ],
)
internal interface AppComponent {

    fun getActivityFactories(): ActivityFactories
}
