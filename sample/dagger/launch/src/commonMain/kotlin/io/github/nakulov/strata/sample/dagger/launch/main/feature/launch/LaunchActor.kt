package io.github.nakulov.strata.sample.dagger.launch.main.feature.launch

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.model.LaunchAction
import io.github.nakulov.strata.sample.dagger.launch.main.feature.launch.model.LaunchState

// Обработчиков нет, потому что нет действий.
internal class LaunchActor : Actor<LaunchAction, LaunchState, LaunchAction>()
