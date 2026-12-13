package io.github.nakulov.strata.screen.fixture.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.news.TestRouter
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import kotlinx.coroutines.flow.StateFlow

class TestViewModel(
    private val feature: ScreenTestFeature,
    private val screenEvents: ScreenTestEvents,
) : StrataViewModel<Int, ScreenTestNews.Shown, TestRouter>(
    features = listOf(feature),
    eventClass = ScreenTestNews.Shown::class,
),
    ScreenTestActions {

    override val viewState: StateFlow<Int> = feature.state

    override fun emit(news: ScreenTestNews) {
        feature.accept(ScreenTestAction.Emit(news))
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
