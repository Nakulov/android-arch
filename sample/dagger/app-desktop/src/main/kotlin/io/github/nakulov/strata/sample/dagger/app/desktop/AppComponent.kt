package io.github.nakulov.strata.sample.dagger.app.desktop

import dagger.Component
import io.github.nakulov.strata.dagger.app.StrataApp
import io.github.nakulov.strata.dagger.stack.MainStack
import io.github.nakulov.strata.dagger.stack.StackFactory
import io.github.nakulov.strata.sample.dagger.app.desktop.window.OpenWindows
import io.github.nakulov.strata.sample.dagger.app.desktop.window.WindowPaymentModule
import io.github.nakulov.strata.sample.dagger.order.storage.OrderStorageModule
import io.github.nakulov.strata.sample.dagger.payment.PaymentStack
import io.github.nakulov.strata.sample.dagger.products.ProductsModule
import javax.inject.Singleton

@StrataApp
@Singleton
@Component(
    modules = [
        StrataAppModule::class,
        OrderStorageModule::class,
        ProductsModule::class,
        WindowPaymentModule::class,
    ],
)
internal interface AppComponent {

    fun getMainStack(): StackFactory<MainStack>

    fun getPaymentStack(): StackFactory<PaymentStack>

    fun getOpenWindows(): OpenWindows
}
