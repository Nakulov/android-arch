package io.github.nakulov.strata.screen.fixture.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.news.TestRouter
import io.github.nakulov.strata.screen.news.ScreenNews
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.VisibilityReason
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

class TestViewModel(
    private val feature: ScreenTestFeature,
    private val screenEvents: ScreenTestEvents,
    private val newsOnHidden: ScreenNews? = null,
) : StrataViewModel<TestViewState, ScreenTestNews.Shown, ScreenTestActions, TestRouter>(
    features = listOf(feature),
    eventClass = ScreenTestNews.Shown::class,
),
    ScreenTestActions {

    override val viewState: StateFlow<TestViewState> = viewStateOf(feature) { count -> TestViewState(count = count) }

    override val actions: ScreenTestActions
        get() = this

    override fun emit(news: ScreenNews) {
        feature.accept(ScreenTestAction.Emit(news))
    }

    override fun onCreate() {
        val state = viewState.value
        screenEvents.onCreate(count = state.count)
    }

    override fun onVisible(reason: VisibilityReason) {
        screenEvents.onVisible(reason)
    }

    // newsOnHidden — News, которую фича выпускает, пока экран скрыт: событие View должно дождаться возврата.
    override fun onHidden(reason: VisibilityReason) {
        screenEvents.onHidden(reason)
        newsOnHidden?.let { news -> emit(news) }
    }
}
