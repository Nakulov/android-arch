package io.github.nakulov.strata.sample.tabs.page.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface PageNavigation : NavigationNews {

    data class OpenPage(
        val title: String,
        val depth: Int,
    ) : PageNavigation

    data object OpenNote : PageNavigation
}
