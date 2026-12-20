package io.github.nakulov.strata.sample.list.detail.filter.feature.filter.model

import io.github.nakulov.strata.core.action.Action
import io.github.nakulov.strata.core.action.Wish
import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter

internal sealed interface ItemFilterAction : Action {

    data class Select(
        val filter: ItemFilter,
    ) : ItemFilterAction,
        Wish
}
