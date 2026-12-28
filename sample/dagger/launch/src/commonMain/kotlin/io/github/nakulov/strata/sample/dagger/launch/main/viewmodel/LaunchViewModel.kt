package io.github.nakulov.strata.sample.dagger.launch.main.viewmodel

import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.LaunchFeature
import io.github.nakulov.strata.sample.dagger.launch.main.view.model.LaunchViewState
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.view.NoActions
import io.github.nakulov.strata.screen.viewmodel.StrataViewModel
import io.github.nakulov.strata.screen.viewmodel.viewStateOf
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class LaunchViewModel
@Inject constructor(
    feature: LaunchFeature,
) : StrataViewModel<LaunchViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = listOf(feature),
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<LaunchViewState> = viewStateOf(feature) { _ -> LaunchViewState }

    override val actions: NoActions = NoActions
}
