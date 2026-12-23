package io.github.nakulov.strata.sample.dagger.order.storage

import dagger.Binds
import dagger.Module
import io.github.nakulov.strata.sample.dagger.order.storage.api.OrderStorage

/** Кладёт [OrderStorage] в граф приложения. */
@Module
interface OrderStorageModule {

    // @Binds, а не @Provides: для @Provides модулю понадобился бы процессор Dagger, а так хватает библиотеки.
    @Binds
    fun bindOrderStorage(storage: MemoryOrderStorage): OrderStorage
}
