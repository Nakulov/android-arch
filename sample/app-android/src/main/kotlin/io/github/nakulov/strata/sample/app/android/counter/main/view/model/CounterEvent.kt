package io.github.nakulov.strata.sample.app.android.counter.main.view.model

import io.github.nakulov.strata.screen.news.ViewNews

internal sealed interface CounterEvent : ViewNews {

    data class Saved(
        val count: Int,
    ) : CounterEvent
}
