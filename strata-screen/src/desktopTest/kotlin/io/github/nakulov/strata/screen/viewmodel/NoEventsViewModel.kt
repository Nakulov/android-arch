package io.github.nakulov.strata.screen.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestNews
import io.github.nakulov.strata.screen.fixture.news.NoActionsRouter
import io.github.nakulov.strata.screen.fixture.viewmodel.TestViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.view.NoActions
import kotlinx.coroutines.flow.StateFlow

// Экран без событий View: eventClass = NoEvents::class — любое событие View от фичи для него чужое.
class NoEventsViewModel(
    private val feature: ScreenTestFeature,
) : StrataViewModel<TestViewState, NoEvents, NoActions, NoActionsRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<TestViewState> = viewStateOf(feature) { count -> TestViewState(count = count) }

    override val actions: NoActions = NoActions

    fun emit(news: ScreenTestNews) {
        feature.accept(ScreenTestAction.Emit(news))
    }
}
