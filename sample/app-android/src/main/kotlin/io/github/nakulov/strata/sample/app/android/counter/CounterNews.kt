package io.github.nakulov.strata.sample.app.android.counter

import io.github.nakulov.strata.screen.news.ViewNews

sealed interface CounterNews {

    data class Saved(
        val count: Int,
    ) : CounterNews, ViewNews

    data object OpenPicker : CounterNews, CounterNavigation
}
