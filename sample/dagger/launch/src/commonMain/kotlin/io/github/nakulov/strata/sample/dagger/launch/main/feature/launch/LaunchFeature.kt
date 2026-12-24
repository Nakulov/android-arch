package io.github.nakulov.strata.sample.dagger.launch.main.feature.launch

import io.github.nakulov.strata.core.Feature
import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.model.LaunchAction
import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.model.LaunchState
import io.github.nakulov.strata.screen.news.NoNavigation

// Пустая: своей логики у Activity магазина нет, всё содержимое — на экранах стека.
class LaunchFeature :
    Feature<LaunchAction, LaunchState, LaunchAction, NoNavigation>(
        initialState = LaunchState,
        actor = LaunchActor(),
        reducer = { state, _ -> state },
    )
