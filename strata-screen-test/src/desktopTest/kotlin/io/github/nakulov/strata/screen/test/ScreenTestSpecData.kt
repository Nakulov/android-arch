package io.github.nakulov.strata.screen.test

import io.github.nakulov.strata.screen.test.fixture.feature.SampleNews
import io.github.nakulov.strata.screen.test.fixture.viewmodel.SampleViewState

const val SAMPLE_INITIAL_COUNT = 0
const val SAMPLE_COUNT = 5
const val SAMPLE_SCENARIO_FAILED = "Сценарий упал"

fun makeShownSnapshot(): ScreenSnapshot<SampleViewState, SampleNews.Shown> {
    return ScreenSnapshot(
        viewState = SampleViewState(count = SAMPLE_COUNT),
        events = listOf(SampleNews.Shown(count = SAMPLE_COUNT)),
    )
}

fun makeRestoredSnapshot(): ScreenSnapshot<SampleViewState, SampleNews.Shown> {
    return ScreenSnapshot(viewState = SampleViewState(count = SAMPLE_COUNT), events = emptyList())
}
