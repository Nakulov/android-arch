package io.github.nakulov.strata.sample.palette

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface PaletteNavigation : NavigationNews {

    data class OpenPicker(
        val selected: String? = null,
    ) : PaletteNavigation
}
