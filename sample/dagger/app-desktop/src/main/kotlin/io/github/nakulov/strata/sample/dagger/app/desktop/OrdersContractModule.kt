package io.github.nakulov.strata.sample.dagger.app.desktop

import dagger.Module
import dagger.Provides
import io.github.nakulov.strata.sample.dagger.orders.api.OrdersContract
import io.github.nakulov.strata.sample.dagger.orders.createOrdersContract

// Временно, до задачи #274: пока контракт в граф кладёт каждое приложение само.
@Module
internal object OrdersContractModule {

    @Provides
    fun provideOrdersContract(): OrdersContract {
        return createOrdersContract()
    }
}
