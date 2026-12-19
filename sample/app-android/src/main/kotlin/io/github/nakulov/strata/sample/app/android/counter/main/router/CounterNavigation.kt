package io.github.nakulov.strata.sample.app.android.counter.main.router

import io.github.nakulov.strata.screen.news.NavigationNews

internal sealed interface CounterNavigation : NavigationNews {

    data object OpenPicker : CounterNavigation
}
