package io.github.nakulov.strata.sample.list.detail.filter.router

import io.github.nakulov.strata.sample.list.detail.api.model.ItemFilter
import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface ItemFilterNavigation : NavigationNews {

    data class Selected(
        val filter: ItemFilter,
    ) : ItemFilterNavigation
}
