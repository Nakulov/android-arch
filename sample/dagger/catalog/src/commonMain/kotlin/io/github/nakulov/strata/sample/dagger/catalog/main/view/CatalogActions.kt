package io.github.nakulov.strata.sample.dagger.catalog.main.view

import io.github.nakulov.strata.screen.view.ViewActions

internal interface CatalogActions : ViewActions {

    fun openProduct(id: Long)

    fun openOrders()
}
