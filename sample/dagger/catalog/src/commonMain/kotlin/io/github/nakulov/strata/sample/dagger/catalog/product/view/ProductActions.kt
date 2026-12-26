package io.github.nakulov.strata.sample.dagger.catalog.product.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface ProductActions : ViewActions {

    fun increase()

    fun decrease()

    fun order()

    fun showOrdered()

    fun close()
}
