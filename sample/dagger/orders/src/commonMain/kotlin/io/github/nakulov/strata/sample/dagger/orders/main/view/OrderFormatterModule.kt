package io.github.nakulov.strata.sample.dagger.orders.main.view

import dagger.Module
import dagger.Provides

private const val QUANTITY_SEPARATOR = " × "

// Модуль одного экрана: разделитель — строка, без модуля Dagger её не создаст.
@Module
internal object OrderFormatterModule {

    @Provides
    fun provideOrderFormatter(): OrderFormatter {
        return OrderFormatter(separator = QUANTITY_SEPARATOR)
    }
}
