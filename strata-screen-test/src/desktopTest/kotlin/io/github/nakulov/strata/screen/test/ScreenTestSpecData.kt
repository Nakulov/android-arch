package io.github.nakulov.strata.screen.test

import io.github.nakulov.strata.screen.test.fixture.feature.SampleNews

const val SAMPLE_INITIAL_COUNT = 0
const val SAMPLE_COUNT = 5

fun makeShownSnapshot(): ScreenSnapshot<Int, SampleNews.Shown> {
    return ScreenSnapshot(
        viewState = SAMPLE_COUNT,
        events = listOf(SampleNews.Shown(count = SAMPLE_COUNT)),
    )
}

fun makeRestoredSnapshot(): ScreenSnapshot<Int, SampleNews.Shown> {
    return ScreenSnapshot(viewState = SAMPLE_COUNT, events = emptyList())
}
