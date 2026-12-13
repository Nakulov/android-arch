package io.github.nakulov.strata.screen.test.fixture.viewmodel

import io.github.nakulov.strata.core.accept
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
) : StrataViewModel<Int, SampleNews.Shown, SampleViewModel, SampleRouter>(
    features = listOf(feature),
    eventClass = SampleNews.Shown::class,
) {

    override val actions: SampleViewModel
        get() = this

    override val viewState: StateFlow<Int> = viewStateOf(feature) { count -> count }

    fun count(value: Int) {
        feature.accept(SampleAction.Count(value))
    }

    fun emit(news: SampleNews) {
        feature.accept(SampleAction.Emit(news))
    }

    override fun onCreate() {
        screenEvents.onCreate(count = viewState.value)
    }

    override fun onVisible(reason: VisibilityReason) {
        screenEvents.onVisible(reason)
    }

    override fun onHidden(reason: VisibilityReason) {
        screenEvents.onHidden(reason)
    }
}
