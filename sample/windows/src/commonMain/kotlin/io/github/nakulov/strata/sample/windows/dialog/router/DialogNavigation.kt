package io.github.nakulov.strata.sample.windows.dialog.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface DialogNavigation : NavigationNews {

    data object Closed : DialogNavigation
}
