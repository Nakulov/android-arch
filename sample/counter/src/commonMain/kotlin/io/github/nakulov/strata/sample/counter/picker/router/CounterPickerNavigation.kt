package io.github.nakulov.strata.sample.counter.picker.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface CounterPickerNavigation : NavigationNews {

    data class Picked(
        val id: Long,
    ) : CounterPickerNavigation
}
