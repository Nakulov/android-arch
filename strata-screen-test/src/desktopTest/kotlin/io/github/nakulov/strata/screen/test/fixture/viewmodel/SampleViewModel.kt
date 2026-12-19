package io.github.nakulov.strata.screen.test.fixture.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.screen.news.ScreenNews
import io.github.nakulov.strata.screen.test.fixture.feature.SampleAction
import io.github.nakulov.strata.screen.test.fixture.feature.SampleFeature
import io.github.nakulov.strata.screen.test.fixture.feature.SampleNews
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

class SampleViewModel(
    private val feature: SampleFeature,
    private val screenEvents: SampleEvents,
) : StrataViewModel<SampleViewState, SampleNews.Shown, SampleActions, SampleRouter>(
    features = listOf(feature),
    eventClass = SampleNews.Shown::class,
),
    SampleActions {

    override val actions: SampleActions
        get() = this

    override val viewState: StateFlow<SampleViewState> = viewStateOf(feature) { count ->
        SampleViewState(count = count)
    }

    override fun count(value: Int) {
        feature.accept(SampleAction.Count(value))
    }

    override fun emit(news: ScreenNews) {
        feature.accept(SampleAction.Emit(news))
    }

    override fun onCreate() {
        val state = viewState.value
        screenEvents.onCreate(count = state.count)
    }

    override fun onVisible(reason: VisibilityReason) {
        screenEvents.onVisible(reason)
    }

    override fun onHidden(reason: VisibilityReason) {
        screenEvents.onHidden(reason)
    }
}
