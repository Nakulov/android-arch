package io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter

// Не сохраняется: набор значений задан фичей и не меняется.
internal data class ItemFilterState(
    val filters: List<ItemFilter>,
)
