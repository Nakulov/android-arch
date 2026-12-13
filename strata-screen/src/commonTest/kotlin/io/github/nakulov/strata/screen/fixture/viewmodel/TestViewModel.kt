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
    private val newsOnHidden: ScreenTestNews? = null,
) : StrataViewModel<Int, ScreenTestNews.Shown, ScreenTestActions, TestRouter>(
    features = listOf(feature),
    eventClass = ScreenTestNews.Shown::class,
),
    ScreenTestActions {

    override val viewState: StateFlow<Int> = feature.state

    override val actions: ScreenTestActions
        get() = this

    override fun emit(news: ScreenTestNews) {
        feature.accept(ScreenTestAction.Emit(news))
    }

    override fun onCreate() {
        screenEvents.onCreate(count = viewState.value)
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
