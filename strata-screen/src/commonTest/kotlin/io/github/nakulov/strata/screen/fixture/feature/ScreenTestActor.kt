package io.github.nakulov.strata.screen.fixture.feature

import io.github.nakulov.strata.core.actor.Actor
import io.github.nakulov.strata.core.actor.Strategy
import kotlinx.coroutines.flow.flowOf

// Effect фикстуры — само действие: проверяется связка экрана, а не логика фичи.
class ScreenTestActor : Actor<ScreenTestAction, Int, ScreenTestAction>() {

    init {
        on<ScreenTestAction.Count>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
        on<ScreenTestAction.Emit>(
            strategy = Strategy.Sequential,
            errorFunction = { _ -> null },
        ) { action, _ -> flowOf(action) }
    }
}
