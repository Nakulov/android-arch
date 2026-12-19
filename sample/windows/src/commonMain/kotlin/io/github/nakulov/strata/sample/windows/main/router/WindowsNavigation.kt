package io.github.nakulov.strata.sample.windows.main.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface WindowsNavigation : NavigationNews {

    data object OpenDialog : WindowsNavigation

    data class OpenPage(
        val number: Int,
    ) : WindowsNavigation

    data class OpenWindow(
        val number: Int,
    ) : WindowsNavigation
}
