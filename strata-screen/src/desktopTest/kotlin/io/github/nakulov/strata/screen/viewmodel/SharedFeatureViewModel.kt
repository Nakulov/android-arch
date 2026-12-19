package io.github.nakulov.strata.screen.viewmodel

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.core.FeatureHandle
import io.github.nakulov.strata.screen.news.NoEvents
import io.github.nakulov.strata.screen.news.NoNavigationRouter
import io.github.nakulov.strata.screen.news.ScreenNews
import io.github.nakulov.strata.screen.view.NoActions
import kotlinx.coroutines.flow.StateFlow

// Экран внутри контейнера: состояние View — из своих фич (registered) и фич контейнера (shared).
class SharedFeatureViewModel(
    registered: List<Feature<*, *, *, out ScreenNews>>,
    shared: List<FeatureHandle<*, *>>,
    feature1: FeatureHandle<*, Int>,
    feature2: FeatureHandle<*, Int>,
) : StrataViewModel<ArityViewState, NoEvents, NoActions, NoNavigationRouter>(
    features = registered,
    sharedFeatures = shared,
    eventClass = NoEvents::class,
) {

    override val viewState: StateFlow<ArityViewState> = viewStateOf(feature1, feature2) { value1, value2 ->
        ArityViewState(values = "$value1$value2")
    }

    override val actions: NoActions = NoActions
}
