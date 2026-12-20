package io.github.nakulov.strata.sample.list.detail.settings.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface ItemSettingsNavigation : NavigationNews {

    data object Closed : ItemSettingsNavigation
}
