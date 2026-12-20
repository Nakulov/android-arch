package io.github.nakulov.strata.sample.list.detail.list.view

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.screen.view.ViewActions

// Действия списка: View открывает элемент и фильтр, Router передаёт в них выбранный фильтр.
internal interface ItemListActions : ViewActions {

    fun openItem(id: Int)

    fun openFilter()

    fun applyFilter(filter: ItemFilter)
}
