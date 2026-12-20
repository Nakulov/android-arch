package io.github.nakulov.strata.sample.list.detail.list.feature.list.model

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter

// Открытого элемента в состоянии нет: им владеет дерево навигации.
internal data class ItemListState(
    val title: String,
    val items: List<Int>,
    val filter: ItemFilter,
)
