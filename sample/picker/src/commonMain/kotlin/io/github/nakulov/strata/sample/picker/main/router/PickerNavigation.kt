package io.github.nakulov.strata.sample.picker.main.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface PickerNavigation : NavigationNews {

    data class Picked(
        val color: String,
    ) : PickerNavigation

    data object Cleared : PickerNavigation
}
