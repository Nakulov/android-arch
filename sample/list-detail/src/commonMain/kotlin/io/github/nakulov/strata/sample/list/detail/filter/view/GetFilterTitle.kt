package io.github.nakulov.strata.sample.list.detail.filter.view

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter

private const val ALL_TITLE = "Все"
private const val EVEN_TITLE = "Чётные"
private const val ODD_TITLE = "Нечётные"

// Одна надпись на список и на фильтр: разойтись они не могут.
internal fun getFilterTitle(filter: ItemFilter): String {
    return when (filter) {
        ItemFilter.All -> ALL_TITLE
        ItemFilter.Even -> EVEN_TITLE
        ItemFilter.Odd -> ODD_TITLE
    }
}
