package io.github.nakulov.strata.sample.dagger.products

import dagger.Binds
import dagger.Module
import io.github.nakulov.strata.sample.dagger.products.api.ProductStorage

/** Кладёт [ProductStorage] в граф приложения. */
@Module
interface ProductsModule {

    // @Binds, а не @Provides: для @Provides модулю понадобился бы процессор Dagger, а так хватает библиотеки.
    @Binds
    fun bindProductStorage(storage: ConstantProductStorage): ProductStorage
}
