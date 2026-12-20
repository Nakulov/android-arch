package io.github.nakulov.strata.sample.list.detail.list.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface ItemListNavigation : NavigationNews {

    data class OpenItem(
        val id: Int,
    ) : ItemListNavigation

    data object OpenFilter : ItemListNavigation
}
