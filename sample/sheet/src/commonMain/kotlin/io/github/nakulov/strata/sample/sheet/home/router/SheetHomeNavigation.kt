package io.github.nakulov.strata.sample.sheet.home.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface SheetHomeNavigation : NavigationNews {

    data object OpenSheet : SheetHomeNavigation
}
