package io.github.nakulov.strata.sample.list.detail.detail.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface ItemDetailNavigation : NavigationNews {

    data object OpenSettings : ItemDetailNavigation
}
