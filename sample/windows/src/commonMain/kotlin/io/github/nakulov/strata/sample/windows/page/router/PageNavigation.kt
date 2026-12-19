package io.github.nakulov.strata.sample.windows.page.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface PageNavigation : NavigationNews {

    data class OpenPage(
        val number: Int,
    ) : PageNavigation
}
