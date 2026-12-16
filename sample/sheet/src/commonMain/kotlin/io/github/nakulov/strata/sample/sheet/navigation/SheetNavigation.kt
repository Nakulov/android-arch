package io.github.nakulov.strata.sample.sheet.navigation

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface SheetNavigation : NavigationNews {

    data class Finished(
        val count: Int,
    ) : SheetNavigation
}
