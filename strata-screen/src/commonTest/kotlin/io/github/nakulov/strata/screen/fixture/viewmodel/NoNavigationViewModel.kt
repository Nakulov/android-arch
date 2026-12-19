package io.github.nakulov.strata.screen.fixture.viewmodel

import io.github.nakulov.strata.core.accept
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestAction
import io.github.nakulov.strata.screen.fixture.feature.ScreenTestFeature
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow

// Экран без переходов, но со своими действиями: готовый Router подходит к любому типу действий.
class NoNavigationViewModel(
    private val feature: ScreenTestFeature,
) : StrataViewModel<TestViewState, NoEvents, NoNavigationActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
),
    NoNavigationActions {

    override val viewState: StateFlow<TestViewState> = viewStateOf(feature) { count -> TestViewState(count = count) }

    override val actions: NoNavigationActions
        get() = this

    override fun changeCount(value: Int) {
        feature.accept(ScreenTestAction.Count(value = value))
    }
}
